package com.xue.aicode.core;

import cn.hutool.json.JSONUtil;
import com.xue.aicode.config.aiServiceFactory.AiCodeGeneratorServiceFactory;
import com.xue.aicode.constant.AppConstant;
import com.xue.aicode.core.projectBuilder.VueProjectBuilder;
import com.xue.aicode.entity.aiResponse.AiResponseMessage;
import com.xue.aicode.entity.aiResponse.FileStructureReadyMessage;
import com.xue.aicode.entity.aiResponse.ToolExecutedMessage;
import com.xue.aicode.entity.aiResponse.ToolRequestMessage;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.model.dto.llm.HtmlCodeResult;
import com.xue.aicode.model.dto.llm.MultiFileCodeResult;
import com.xue.aicode.model.enums.CodeGenTypeEnum;
import com.xue.aicode.parser.CodeParserExecutor;
import com.xue.aicode.saver.CodeFileSaverExecutor;
import com.xue.aicode.service.AiCodeGeneratorService;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.PartialThinking;
import dev.langchain4j.service.tool.BeforeToolExecution;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.tool.ToolExecution;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.File;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-17 21:24
 * @description : AI 代码生成外观类，组合生成和保存功能
 */
@Slf4j
@Service
public class AiCodeGeneratorFacade {
    @Resource
    VueProjectBuilder vueProjectBuilder;

    @Resource
    private AiCodeGeneratorServiceFactory aiCodeGeneratorServiceFactory;
    /**
     * 通用流式代码处理方法
     *
     * @param codeStream  代码流
     * @param codeGenType 代码生成类型
     * @return 流式响应
     */
    private Flux<String> processCodeStream(Flux<String> codeStream, CodeGenTypeEnum codeGenType,Long appId) {
        StringBuilder codeBuilder = new StringBuilder();
        // 实时收集代码片段
        return codeStream.doOnNext(codeBuilder::append).doOnComplete(() -> {
            // 流式返回完成后保存代码
            try {
                String completeCode = codeBuilder.toString();
                // 使用执行器解析代码
                Object parsedResult = CodeParserExecutor.executeParser(completeCode, codeGenType);
                // 使用执行器保存代码
                File savedDir = CodeFileSaverExecutor.executeSaver(parsedResult, codeGenType,appId);
                log.info("保存成功，路径为：{}", savedDir.getAbsolutePath());
                
                // 发送文件结构准备就绪消息
                String projectPath = savedDir.getName();
                FileStructureReadyMessage fileStructureReadyMessage = new FileStructureReadyMessage(projectPath, appId, codeGenType.getValue());
                // 注意：这里我们不能直接发送消息，因为流已经完成
                // 前端需要通过其他方式获取文件结构信息
            } catch (Exception e) {
                log.error("保存失败: {}", e.getMessage());
            }
        });
    }

    /**
     * 将 TokenStream 转换为 Flux<String>，并传递工具调用信息
     *
     * @param tokenStream TokenStream 对象
     * @return Flux<String> 流式响应
     */
    private Flux<String> processTokenStream(TokenStream tokenStream,Long appId) {
        return Flux.create(sink -> {
            // 添加时间戳用于调试
            String startTime = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
            log.info("🚀 [{}] 开始处理 TokenStream", startTime);
            
            tokenStream.onPartialResponse((String partialResponse) -> {
                        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
                        AiResponseMessage aiResponseMessage = new AiResponseMessage(partialResponse);
                        log.info("📝 [{}] Ai response: {}", timestamp, aiResponseMessage.getData().substring(0, Math.min(50, aiResponseMessage.getData().length())));
                        sink.next(JSONUtil.toJsonStr(aiResponseMessage));
                    })
                    .onPartialThinking((PartialThinking thinking) -> {
                        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
                        AiResponseMessage aiResponseMessage = new AiResponseMessage(thinking.text());
                        log.info("💭 [{}] Ai thinking response: {}", timestamp, aiResponseMessage.getData().substring(0, Math.min(50, aiResponseMessage.getData().length())));
                        sink.next(JSONUtil.toJsonStr(aiResponseMessage));
                    })
                    .beforeToolExecution((BeforeToolExecution beforeToolExecution) -> {
                        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
                        ToolExecutionRequest toolExecutionRequest = beforeToolExecution.request();
                        ToolRequestMessage toolRequestMessage = new ToolRequestMessage(toolExecutionRequest);
                        log.info("🔧 [{}] 工具调用开始 - toolName:{},arguments:{},", timestamp, toolRequestMessage.getName(), toolRequestMessage.getArguments());
                        // 立即发送工具调用信息，不等待工具执行
                        sink.next(JSONUtil.toJsonStr(toolRequestMessage));
                        log.info("🔧 [{}] 工具调用信息已发送到前端", timestamp);
                    })
//                    .onPartialToolExecutionRequest((index, toolExecutionRequest) -> {
//                        ToolRequestMessage toolRequestMessage = new ToolRequestMessage(toolExecutionRequest);
//                        sink.next(JSONUtil.toJsonStr(toolRequestMessage));
//                    })
                    .onToolExecuted((ToolExecution toolExecution) -> {
                        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
                        ToolExecutedMessage toolExecutedMessage = new ToolExecutedMessage(toolExecution);
                        //Tool Execution details
                        log.info("✅ [{}] 工具执行完成 - name:{},arguments:{},result:{}", timestamp, toolExecutedMessage.getName(), toolExecutedMessage.getArguments(), toolExecutedMessage.getResult());
                        sink.next(JSONUtil.toJsonStr(toolExecutedMessage));
                    })
                    .onCompleteResponse((ChatResponse response) -> {
                        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
                        log.info("🏁 [{}] TokenStream 完成", timestamp);
                        String buildProjectPath = AppConstant.CODE_OUTPUT_ROOT_DIR +"/vue_project_" + appId ;
                        //异步构建项目
                        vueProjectBuilder.buildProjectAsync(buildProjectPath);
                        sink.complete();
                    })
                    .onError((Throwable error) -> {
                        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
                        log.error("❌ [{}] TokenStream 错误", timestamp, error);
                        sink.error(error);
                    })
                    .start();
        });
    }



    /**类型：单文件
     * 统一入口：根据类型生成并保存代码（非流式）
     *
     * @param userMessage     用户提示词
     * @param codeGenTypeEnum 生成类型
     * @return 保存的目录
     */
    public File generateAndSaveCode(String userMessage, CodeGenTypeEnum codeGenTypeEnum,Long appId) {
        AiCodeGeneratorService aiCodeGeneratorServiceCache = aiCodeGeneratorServiceFactory.getAiCodeGeneratorService(appId);
        if (codeGenTypeEnum == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "生成类型为空");
        }
        return switch (codeGenTypeEnum) {
            case HTML -> {
                HtmlCodeResult result = aiCodeGeneratorServiceCache.generateHtmlCode(userMessage);
                yield CodeFileSaverExecutor.executeSaver(result, CodeGenTypeEnum.HTML,appId);
            }
            case MULTI_FILE -> {
                MultiFileCodeResult result = aiCodeGeneratorServiceCache.generateMultiFileCode(userMessage);
                yield CodeFileSaverExecutor.executeSaver(result, CodeGenTypeEnum.MULTI_FILE,appId);
            }
            default -> {
                String errorMessage = "不支持的生成类型：" + codeGenTypeEnum.getValue();
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, errorMessage);
            }
        };
    }

    /** 类型：单文件
     * 统一入口：根据类型生成单文件并保存代码（流式）
     *
     * @param userMessage     用户提示词
     * @param codeGenTypeEnum 生成类型
     */
    public Flux<String> generateAndSaveCodeStream(AiCodeGeneratorService aiCodeGeneratorService,String userMessage, CodeGenTypeEnum codeGenTypeEnum,Long appId) {
//        AiCodeGeneratorService aiCodeGeneratorService = aiCodeGeneratorServiceFactory.getAiCodeGeneratorService(appId, codeGenTypeEnum);
        if (codeGenTypeEnum == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "生成类型为空");
        }
        return switch (codeGenTypeEnum) {
            case HTML -> {
                Flux<String> codeStream = aiCodeGeneratorService.generateHtmlCodeStream(userMessage);
                yield processCodeStream(codeStream, CodeGenTypeEnum.HTML,appId);
            }
            case MULTI_FILE -> {
                Flux<String> codeStream = aiCodeGeneratorService.generateMultiFileCodeStream(userMessage);
                yield processCodeStream(codeStream, CodeGenTypeEnum.MULTI_FILE,appId);
            }
            case VUE_PROJECT -> {
                TokenStream tokenStream = aiCodeGeneratorService.generateVueProjectCodeStream(appId, userMessage);
                yield processTokenStream(tokenStream,appId);
            }
            case CHAT_GEN -> aiCodeGeneratorService.chatWithUser(appId, userMessage);
            default -> {
                String errorMessage = "不支持的生成类型：" + codeGenTypeEnum.getValue();
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, errorMessage);
            }
        };
    }


//    /**
//     * 生成 HTML 模式的代码并保存
//     *
//     * @param userMessage 用户提示词
//     * @return 保存的目录
//     */
//    private File generateAndSaveHtmlCode(String userMessage) {
//        HtmlCodeResult result = aiCodeGeneratorServiceDefault.generateHtmlCode(userMessage);
//        return CodeFileSaver.saveHtmlCodeResult(result);
//    }

//    /**
//     * 生成多文件模式的代码并保存
//     *
//     * @param userMessage 用户提示词
//     * @return 保存的目录
//     */
//    private File generateAndSaveMultiFileCode(String userMessage) {
//        MultiFileCodeResult result = aiCodeGeneratorServiceDefault.generateMultiFileCode(userMessage);
//        return CodeFileSaver.saveMultiFileCodeResult(result);
//    }

//    private Flux<String> generateAndSaveHtmlCodeStream(String userMessage){
//        Flux<String> htmlCodeStream = aiCodeGeneratorServiceDefault.generateHtmlCodeStream(userMessage);
//        // 当流式返回生成代码完成后，再保存代码
//        StringBuilder codeBuilder = new StringBuilder();
//        return htmlCodeStream
//                .doOnNext(codeBuilder::append)
//                .doOnComplete(() -> {
//                    try {
//                        String completeHtmlCode = codeBuilder.toString();
//                        //解析Html代码
//                        HtmlCodeResult htmlCodeResult = CodeParser.parseHtmlCode(completeHtmlCode);
//                        File file = CodeFileSaver.saveHtmlCodeResult(htmlCodeResult);
//                        log.info("保存的目录：{}", file.getAbsolutePath());
//                    }catch (Exception e){
//                        log.error("保存代码出错：{}", e.getMessage());
//                    }
//                });
//    }
//    /**
//     * 生成多文件模式的代码并保存（流式）
//     *
//     * @param userMessage 用户提示词
//     * @return 保存的目录
//     */
//    private Flux<String> generateAndSaveMultiFileCodeStream(String userMessage) {
//        Flux<String> result = aiCodeGeneratorServiceDefault.generateMultiFileCodeStream(userMessage);
//        // 当流式返回生成代码完成后，再保存代码
//        StringBuilder codeBuilder = new StringBuilder();
//        // 实时收集代码片段
//        return result
//                .doOnNext(chunk ->{
//                    codeBuilder.append(chunk);
//                    log.info("接收到代码片段：{}\n", chunk);
//                })
//                .doOnComplete(() -> {
//                    // 流式返回完成后保存代码
//                    try {
//                        String completeMultiFileCode = codeBuilder.toString();
//                        MultiFileCodeResult multiFileResult = CodeParser.parseMultiFileCode(completeMultiFileCode);
//                        // 保存代码到文件
//                        File savedDir = CodeFileSaver.saveMultiFileCodeResult(multiFileResult);
//                        log.info("保存成功，路径为：{}", savedDir.getAbsolutePath());
//                    } catch (Exception e) {
//                        log.error("保存失败: {}", e.getMessage());
//                    }
//                });
//    }

}
