package com.xue.aicode.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.xue.aicode.config.aiServiceFactory.AICodeGenAppNameServiceFactory;
import com.xue.aicode.config.aiServiceFactory.AiCodeGeneratorServiceFactory;
import com.xue.aicode.constant.AppConstant;
import com.xue.aicode.constant.UserConstant;
import com.xue.aicode.core.AiCodeGeneratorFacade;
import com.xue.aicode.core.StreamHandlerExecutor;
import com.xue.aicode.entity.app.App;
import com.xue.aicode.entity.user.User;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.exception.ThrowUtils;
import com.xue.aicode.mapper.AppMapper;
import com.xue.aicode.model.dto.app.AppAddRequest;
import com.xue.aicode.model.dto.app.AppQueryRequest;
import com.xue.aicode.model.dto.app.AppUpdateRequest;
import com.xue.aicode.model.enums.CodeGenTypeEnum;
import com.xue.aicode.model.vo.AppVO;
import com.xue.aicode.saver.CodeFileSaverTemplate;
import com.xue.aicode.service.*;

import com.xue.aicode.utils.SpringContextUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 应用 服务实现类。
 *
 * @author xuehw
 * @since 2025-08-13
 */
@Slf4j
@Service
public class AppServiceImpl extends ServiceImpl<AppMapper, App> implements AppService {

    @Autowired
    private UserService userService;

    @Resource
    AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Resource
    AiCodeGeneratorServiceFactory aiCodeGeneratorServiceFactory;
    @Resource
    private ChatHistoryService chatHistoryService;

    @Resource
    StreamHandlerExecutor streamHandlerExecutor;

    @Resource
    ScreenshotService screenshotService;

    @Resource
    AiCodeGenTypeRoutingService aiCodeGenTypeRoutingService;


    // 用于管理正在进行的生成任务
    private final ConcurrentHashMap<Long, AtomicBoolean> runningTasks = new ConcurrentHashMap<>();
    @Override
    public long addApp(AppAddRequest appAddRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(appAddRequest == null, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(StrUtil.isBlank(appAddRequest.getInitPrompt()), ErrorCode.PARAMS_ERROR, "初始化提示词不能为空");
        User loginUser = userService.getLoginUser(request);
        App app = new App();
        BeanUtil.copyProperties(appAddRequest, app);
        app.setUserId(loginUser.getId());
        boolean result = this.save(app);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        log.info("应用创建成功！Id：{},类型：{}", app.getId(), app.getCodeGenType());
        return app.getId();
    }

    @Override
    public App getAppById(Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        App app = this.getById(id);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR);
        return app;
    }

    @Override
    public AppVO getAppVOById(Long id) {
        App app = getAppById(id);
        return getAppVO(app);
    }

    @Override
    public boolean updateApp(AppUpdateRequest appUpdateRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(appUpdateRequest == null || appUpdateRequest.getId() == null, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(StrUtil.isBlank(appUpdateRequest.getAppName()), ErrorCode.PARAMS_ERROR, "应用名称不能为空");
        
        App oldApp = getAppById(appUpdateRequest.getId());
        User loginUser = userService.getLoginUser(request);
        
        // 只有管理员或者应用创建者可以修改
        if (!UserConstant.ADMIN_ROLE.equals(loginUser.getUserRole()) && !isAppBelongToUser(oldApp, loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        
        App app = new App();
        BeanUtil.copyProperties(appUpdateRequest, app);
        boolean result = this.updateById(app);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return true;
    }

    @Override
    public boolean deleteApp(Long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        
        App app = getAppById(id);
        User loginUser = userService.getLoginUser(request);
        
        // 只有管理员或者应用创建者可以删除
        if (!UserConstant.ADMIN_ROLE.equals(loginUser.getUserRole()) && !isAppBelongToUser(app, loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        
        // 先删除应用相关的对话历史
        chatHistoryService.deleteChatHistoryByAppId(id);
        
        boolean result = this.removeById(id);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return true;
    }

    @Override
    public Page<AppVO> listMyAppByPage(AppQueryRequest appQueryRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(appQueryRequest == null, ErrorCode.PARAMS_ERROR);
        
        User loginUser = userService.getLoginUser(request);
        appQueryRequest.setUserId(loginUser.getId());
        
        // 限制每页最多20个
        int pageSize = (int) Math.min(appQueryRequest.getPageSize(), 20);
        appQueryRequest.setPageSize(pageSize);
        
        long pageNum = appQueryRequest.getPageNum();
        Page<App> appPage = this.page(Page.of(pageNum, pageSize),
                getQueryWrapper(appQueryRequest));
        
        Page<AppVO> appVOPage = new Page<>(pageNum, pageSize, appPage.getTotalRow());
        List<AppVO> appVOList = getAppVOList(appPage.getRecords());
        appVOPage.setRecords(appVOList);
        return appVOPage;
    }

    @Override
    public Page<AppVO> listFeaturedAppByPage(AppQueryRequest appQueryRequest) {
        ThrowUtils.throwIf(appQueryRequest == null, ErrorCode.PARAMS_ERROR);
        
        // 限制每页最多20个
        int pageSize = (int) Math.min(appQueryRequest.getPageSize(), 20);
        appQueryRequest.setPageSize(pageSize);
        appQueryRequest.setPriority(AppConstant.GOOD_APP_PRIORITY);
        long pageNum = appQueryRequest.getPageNum();
        QueryWrapper queryWrapper = getQueryWrapper(appQueryRequest);
        // 精选应用按优先级排序
        queryWrapper.orderBy("priority desc");
        
        Page<App> appPage = this.page(Page.of(pageNum, pageSize), queryWrapper);
        
        Page<AppVO> appVOPage = new Page<>(pageNum, pageSize, appPage.getTotalRow());
        List<AppVO> appVOList = getAppVOList(appPage.getRecords());
        appVOPage.setRecords(appVOList);
        return appVOPage;
    }

    @Override
    public Page<AppVO> listAppByPage(AppQueryRequest appQueryRequest) {
        ThrowUtils.throwIf(appQueryRequest == null, ErrorCode.PARAMS_ERROR);
        
        long pageNum = appQueryRequest.getPageNum();
        long pageSize = appQueryRequest.getPageSize();
        Page<App> appPage = this.page(Page.of(pageNum, pageSize),
                getQueryWrapper(appQueryRequest));
        
        Page<AppVO> appVOPage = new Page<>(pageNum, pageSize, appPage.getTotalRow());
        List<AppVO> appVOList = getAppVOList(appPage.getRecords());
        appVOPage.setRecords(appVOList);
        return appVOPage;
    }

    @Override
    public AppVO getAppVO(App app) {
        if (app == null) {
            return null;
        }
        AppVO appVO = new AppVO();
        BeanUtil.copyProperties(app, appVO);
        return appVO;
    }

    @Override
    public List<AppVO> getAppVOList(List<App> appList) {
        if (appList == null) {
            return null;
        }
        return appList.stream().map(this::getAppVO).toList();
    }

    @Override
    public QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        
        String appName = appQueryRequest.getAppName();
        String codeGenType = appQueryRequest.getCodeGenType();
        Long userId = appQueryRequest.getUserId();
        Integer priority = appQueryRequest.getPriority();
        String sortedField = appQueryRequest.getSortField();
        String sortedOrder = appQueryRequest.getSortOrder();
        // 拼接查询条件
        if (StrUtil.isNotBlank(appName)) {
            queryWrapper.like("appName", appName );
        }
        if (StrUtil.isNotBlank(codeGenType)) {
            queryWrapper.like("codeGenType", codeGenType);
        }
        if (userId != null && userId > 0) {
            queryWrapper.eq("userId", userId);
        }
        if (priority != null && priority > 0) {
            queryWrapper.eq("priority", priority);
        }
        if(StrUtil.isNotBlank(sortedField)){
            queryWrapper.orderBy(sortedField, "asc".equals(sortedOrder));
        }else {
            queryWrapper.orderBy("createTime desc");
        }
        return queryWrapper;
    }

    @Override
    public boolean isAppBelongToUser(App app, Long userId) {
        return app != null && app.getUserId() != null && app.getUserId().equals(userId);
    }

    @Override
    public Flux<String> chatToGenCode(Long appId, String message, User loginUser) {
        // 1. 参数校验
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用 ID 不能为空");
        ThrowUtils.throwIf(StrUtil.isBlank(message), ErrorCode.PARAMS_ERROR, "用户消息不能为空");
        // 2. 查询应用信息
        App app = this.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在");
        
        // 3. 验证用户是否有权限访问该应用，仅本人可以生成代码
        if (!app.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限访问该应用");
        }

        CodeGenTypeEnum codeGenTypeEnum = aiCodeGenTypeRoutingService.routeCodeGenType(app.getInitPrompt());
        // 4. 设置模式
        app.setCodeGenType(codeGenTypeEnum.getValue());
        this.updateById(app);
        // 5. 如果应用名称为空，则异步生成应用名称
        if(StrUtil.isBlank(app.getAppName())){
            // 5.1 异步更新应用名称（在权限验证通过后执行）
            CompletableFuture.runAsync(() -> {
                try {
                    AiCodeGenAppNameService genAppNameService = SpringContextUtil.getBean(AiCodeGenAppNameService.class);
                    String appName = genAppNameService.generateNameByPrompt(message);
                    log.info("应用名称生成成功，appId: {}, appName: {}", appId, appName);
                    if (StrUtil.isNotBlank(appName)) {
                        App updateApp = new App();
                        updateApp.setId(appId);
                        updateApp.setAppName(appName);
                        this.updateById(updateApp);
                    }
                } catch (Exception e) {
                    log.error("异步更新应用名称失败，appId: {}, error: {}", appId, e.getMessage(), e);
                }
            });
        }
        //6. 保存用户消息到对话历史
        chatHistoryService.saveUserMessage(appId, message, loginUser.getId());
        
        // 注册生成任务
        registerGenerationTask(appId);
        
        //整体链路使用 aiCodeGeneratorService
        AiCodeGeneratorService aiCodeGeneratorService = aiCodeGeneratorServiceFactory.getAiCodeGeneratorService(appId, codeGenTypeEnum);
        // 7. 调用 AI 生成代码并收集完整响应
        Flux<String> contentFlux = aiCodeGeneratorFacade.generateAndSaveCodeStream(aiCodeGeneratorService,message, codeGenTypeEnum, appId);


        // 8. 处理流数据，添加停止检查
        return streamHandlerExecutor.doExecute(contentFlux, chatHistoryService, appId, loginUser, codeGenTypeEnum)
                .doOnNext(chunk -> {
                    // 检查是否应该停止生成
                    if (shouldStopGeneration(appId)) {
                        throw new RuntimeException("生成已被用户停止");
                    }
                })
                .doOnComplete(() -> {
                    // 生成完成，注销任务
                    unregisterGenerationTask(appId);
                })
                .doOnError(throwable -> {
                    // 生成出错，注销任务
                    unregisterGenerationTask(appId);
                });
    }


    public String deployApp(Long appId, User loginUser){
        //1.先校验参数
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用 ID 不能为空");
        App app = this.getById(appId);
        //2.校验App权限
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在");
        //3.校验用户权限
        ThrowUtils.throwIf(!app.getUserId().equals(loginUser.getId()), ErrorCode.NO_AUTH_ERROR, "无权限访问该应用");
        //4.检查是否已有deployKey
        String deployKey = app.getDeployKey();
        if(StrUtil.isBlank(deployKey)){
            deployKey = RandomUtil.randomString(6);
        }
        CodeGenTypeEnum codeGenTypeEnumByValue = CodeGenTypeEnum.getCodeGenTypeEnumByValue(app.getCodeGenType());
        ThrowUtils.throwIf(codeGenTypeEnumByValue == null, ErrorCode.SYSTEM_ERROR, "不支持的代码生成类型");
        String dirPath = CodeFileSaverTemplate.buildPath(codeGenTypeEnumByValue.getValue(), appId);
        File sourceFile = new File(dirPath);
        if(!sourceFile.exists()){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "源代码不存在！请先生成代码");
        }

        String deployPath = AppConstant.CODE_DEPLOY_ROOT_DIR
                + File.separator
                + deployKey;

        File deployFile = new File(deployPath);
        //若是Vue项目，则进行特殊处理
        if(codeGenTypeEnumByValue == CodeGenTypeEnum.VUE_PROJECT){
            //判断是否需要构建
            // 检查 dist 目录是否存在
            File distDir = new File(sourceFile, "dist");
            ThrowUtils.throwIf(!distDir.exists(), ErrorCode.SYSTEM_ERROR, "Vue 项目构建完成但未生成 dist 目录");
            // 将 dist 目录作为部署源
            sourceFile = distDir;
            log.info("Vue 项目构建成功，将部署 dist 目录: {}", distDir.getAbsolutePath());
        }
        try {
            FileUtil.copyContent(sourceFile, deployFile, true);
        }catch (Exception e){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "复制源代码到部署路径失败");
        }
        App app1 = new App();
        app1.setId(appId);
        app.setDeployKey(deployKey);
        app1.setDeployedTime(LocalDateTime.now());
        boolean result = this.updateById(app1);
        ThrowUtils.throwIf(!result, ErrorCode.SYSTEM_ERROR, "更新应用信息失败");
        //4.生成部署的URL
        String appDeployUrl = String.format("%s/%s", AppConstant.CODE_DEPLOY_HOST, deployKey);
        //5.异步生成截图并更新应用封面
        generateAppScreenshotAsync(appId, appDeployUrl);
        //5.返回部署地址
        return appDeployUrl;
    }
    /**
     * 异步生成应用截图并更新封面
     *
     * @param appId  应用ID
     * @param appUrl 应用访问URL
     **/
    @Override
    public void generateAppScreenshotAsync(Long appId, String appUrl) {
        // 使用虚拟线程异步执行
        Thread.startVirtualThread(() -> {
            // 调用截图服务生成截图并上传
            String screenshotUrl = screenshotService.generateAndUploadScreenshot(appUrl);
            // 更新应用封面字段
            App updateApp = new App();
            updateApp.setId(appId);
            updateApp.setCover(screenshotUrl);
            boolean updated = this.updateById(updateApp);
            ThrowUtils.throwIf(!updated, ErrorCode.OPERATION_ERROR, "更新应用封面字段失败");
        });
    }

    @Override
    public boolean stopCodeGeneration(Long appId, User loginUser) {
        // 1. 验证应用权限
        App app = this.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在");
        ThrowUtils.throwIf(!app.getUserId().equals(loginUser.getId()), ErrorCode.NO_AUTH_ERROR, "无权限操作该应用");

        // 2. 检查是否有正在进行的生成任务
        java.util.concurrent.atomic.AtomicBoolean stopFlag = runningTasks.get(appId);
        if (stopFlag != null) {
            // 设置停止标志
            stopFlag.set(true);
            // 从管理器中移除
            runningTasks.remove(appId);

            log.info("已停止应用 {} 的代码生成任务", appId);
            return true;
        }

        log.info("应用 {} 没有正在进行的生成任务", appId);
        return false;
    }

    /**
     * 检查是否应该停止生成
     */
    private boolean shouldStopGeneration(Long appId) {
        AtomicBoolean stopFlag = runningTasks.get(appId);
        return stopFlag != null && stopFlag.get();
    }

    /**
     * 注册生成任务
     */
    private void registerGenerationTask(Long appId) {
        runningTasks.put(appId, new AtomicBoolean(false));
    }

    /**
     * 注销生成任务
     */
    private void unregisterGenerationTask(Long appId) {
        runningTasks.remove(appId);
    }
}
