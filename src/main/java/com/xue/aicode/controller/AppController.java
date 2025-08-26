package com.xue.aicode.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.mybatisflex.core.paginate.Page;
import com.xue.aicode.annotation.AuthCheck;
import com.xue.aicode.annotation.RateLimit;
import com.xue.aicode.common.BaseResponse;
import com.xue.aicode.common.DeleteRequest;
import com.xue.aicode.common.ResultUtils;
import com.xue.aicode.config.ratelimit.RateLimitType;
import com.xue.aicode.constant.AppConstant;
import com.xue.aicode.constant.UserConstant;
import com.xue.aicode.entity.user.User;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.exception.ThrowUtils;
import com.xue.aicode.model.dto.app.*;
import com.xue.aicode.model.vo.AppVO;
import com.xue.aicode.service.*;
import com.xue.aicode.core.JsonMessageStreamHandler;
import com.xue.aicode.utils.SpringContextUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.xue.aicode.entity.app.App;
import reactor.core.publisher.Flux;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 应用 控制层。
 *
 * @author xuehw
 * @since 2025-08-13
 */
@Tag(name = "应用管理", description = "应用的增删改查等操作")
@RestController
@RequestMapping("/app")
public class AppController {

    @Resource
    private AppService appService;
    @Resource
    private UserService userService;
    @Resource
    private ProjectDownloadService projectDownloadService;


    /**
     * 创建应用
     */
    @Operation(summary = "创建应用", description = "用户创建新应用")
    @ApiResponse(responseCode = "200", description = "创建成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/add")
    public BaseResponse<Long> addApp(@RequestBody AppAddRequest appAddRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(appAddRequest == null, ErrorCode.PARAMS_ERROR);
        long appId = appService.addApp(appAddRequest, request);
        return ResultUtils.success(appId);
    }

    /**
     * 根据 id 获取应用
     */
    @Operation(summary = "根据ID获取应用", description = "根据应用ID获取应用详细信息")
    @ApiResponse(responseCode = "200", description = "获取成功", 
                content = @Content(schema = @Schema(implementation = App.class)))
    @GetMapping("/get")
    public BaseResponse<App> getAppById(long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        App app = appService.getAppById(id);
        return ResultUtils.success(app);
    }

    /**
     * 根据 id 获取应用VO
     */
    @Operation(summary = "根据ID获取应用VO", description = "根据应用ID获取应用视图对象")
    @ApiResponse(responseCode = "200", description = "获取成功", 
                content = @Content(schema = @Schema(implementation = AppVO.class)))
    @GetMapping("/get/vo")
    public BaseResponse<AppVO> getAppVOById(long id) {
        BaseResponse<App> response = getAppById(id);
        App app = response.getData();
        return ResultUtils.success(appService.getAppVO(app));
    }

    /**
     * 更新应用
     */
    @Operation(summary = "更新应用", description = "用户更新自己的应用信息")
    @ApiResponse(responseCode = "200", description = "更新成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/update")
    public BaseResponse<Boolean> updateApp(@RequestBody AppUpdateRequest appUpdateRequest, HttpServletRequest request) {
        if (appUpdateRequest == null || appUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = appService.updateApp(appUpdateRequest, request);
        return ResultUtils.success(result);
    }

    /**
     * 删除应用
     */
    @Operation(summary = "删除应用", description = "用户删除自己的应用")
    @ApiResponse(responseCode = "200", description = "删除成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteApp(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = appService.deleteApp(deleteRequest.getId(), request);
        return ResultUtils.success(result);
    }

    /**
     * 分页获取我的应用列表
     */
    @Operation(summary = "分页获取我的应用列表", description = "用户分页获取自己的应用列表")
    @ApiResponse(responseCode = "200", description = "获取成功", 
                content = @Content(schema = @Schema(implementation = Page.class)))
    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<AppVO>> listMyAppByPage(@RequestBody AppQueryRequest appQueryRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(appQueryRequest == null, ErrorCode.PARAMS_ERROR);
        Page<AppVO> appVOPage = appService.listMyAppByPage(appQueryRequest, request);
        return ResultUtils.success(appVOPage);
    }

    /**
     * 分页获取精选应用列表
     */
    @Operation(summary = "分页获取精选应用列表", description = "分页获取精选应用列表")
    @ApiResponse(responseCode = "200", description = "获取成功", 
                content = @Content(schema = @Schema(implementation = Page.class)))
    @PostMapping("/good/list/page/vo")
    @Cacheable(
            value = "good_app_page",
            key = "T(com.xue.aicode.config.redis.CacheKeyUtils).generateSafeKey(#appQueryRequest)",
            condition = "#appQueryRequest.pageNum <= 10"
    )
    public BaseResponse<Page<AppVO>> listFeaturedAppByPage(@RequestBody AppQueryRequest appQueryRequest) {
        ThrowUtils.throwIf(appQueryRequest == null, ErrorCode.PARAMS_ERROR);
        Page<AppVO> appVOPage = appService.listFeaturedAppByPage(appQueryRequest);
        return ResultUtils.success(appVOPage);
    }

    /**
     * 管理员删除应用
     */
    @Operation(summary = "管理员删除应用", description = "管理员删除任意应用")
    @ApiResponse(responseCode = "200", description = "删除成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/admin/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteAppByAdmin(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = appService.removeById(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 管理员更新应用
     */
    @Operation(summary = "管理员更新应用", description = "管理员更新任意应用信息")
    @ApiResponse(responseCode = "200", description = "更新成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/admin/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateAppByAdmin(@RequestBody AppAdminUpdateRequest appAdminUpdateRequest) {
        if (appAdminUpdateRequest == null || appAdminUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        App appById = appService.getAppById(appAdminUpdateRequest.getId());
        if(appById == null){
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        App app = new App();
        BeanUtil.copyProperties(appAdminUpdateRequest, app);
        app.setEditTime(LocalDateTime.now());
        boolean result = appService.updateById(app);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**
     * 管理员分页获取应用列表
     */
    @Operation(summary = "管理员分页获取应用列表", description = "管理员分页获取应用列表，支持条件查询")
    @ApiResponse(responseCode = "200", description = "获取成功", 
                content = @Content(schema = @Schema(implementation = Page.class)))
    @PostMapping("/admin/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<AppVO>> listAppByPage(@RequestBody AppQueryRequest appQueryRequest) {
        ThrowUtils.throwIf(appQueryRequest == null, ErrorCode.PARAMS_ERROR);
        Page<AppVO> appVOPage = appService.listAppByPage(appQueryRequest);
        return ResultUtils.success(appVOPage);
    }

    /**
     * 管理员根据 id 查看应用详情
     */
    @Operation(summary = "管理员查看应用详情", description = "管理员根据应用ID查看应用详细信息")
    @ApiResponse(responseCode = "200", description = "获取成功", 
                content = @Content(schema = @Schema(implementation = App.class)))
    @GetMapping("/admin/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<App> getAppByIdByAdmin(long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        App app = appService.getById(id);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(app);
    }
    @Operation(summary = "生成网站", description = "根据提示词生成网站")
    @GetMapping(value = "/chat/gen/code", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @RateLimit(limitType = RateLimitType.USER, count = 5, time = 60, message = "AI 对话请求过于频繁，请稍后再试")
    public Flux<ServerSentEvent<String>> chatToGenCode(@RequestParam Long appId,
                                                       @RequestParam String message,
                                                       HttpServletRequest request) {
        //1.参数校验
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用ID无效");
        ThrowUtils.throwIf(StrUtil.isBlank(message), ErrorCode.PARAMS_ERROR, "用户消息不能为空");

        //2.获取当前登录用户
        User loginUser = userService.getLoginUser(request);

        //3.调用服务生成代码（流式）
        Flux<String> contentFlux = appService.chatToGenCode(appId, message, loginUser);

        return contentFlux
                .map(chunk -> {
                    // 将内容包装成JSON对象
                    Map<String, String> wrapper = Map.of("d", chunk);
                    String jsonData = JSONUtil.toJsonStr(wrapper);
                    return ServerSentEvent.<String>builder()
                            .data(jsonData)
                            .build();
                })
                .concatWith(Flux.just(ServerSentEvent.<String>builder()
                        .event("done")
                        .data("")
                        .build()));
    }

    @Operation(summary = "停止生成", description = "停止正在进行的代码生成")
    @PostMapping("/chat/stop/gen")
    public BaseResponse<String> stopCodeGeneration(@RequestParam Long appId, HttpServletRequest request) {
        //1.参数校验
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用ID无效");

        //2.获取当前登录用户
        User loginUser = userService.getLoginUser(request);

        //3.调用服务停止生成
        boolean stopped = appService.stopCodeGeneration(appId, loginUser);

        if (stopped) {
            return ResultUtils.success("生成已停止");
        } else {
            return (BaseResponse<String>) ResultUtils.error(ErrorCode.OPERATION_ERROR, "没有正在进行的生成任务");
        }
    }

    @Operation(summary = "测试工具调用实时性", description = "测试工具调用信息是否能够实时返回")
    @GetMapping(value = "/chat/test/tool-call", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> testToolCallRealTime(HttpServletRequest request) {
        //1.获取当前登录用户
        User loginUser = userService.getLoginUser(request);
        
        //2.获取JsonMessageStreamHandler实例
        JsonMessageStreamHandler jsonMessageStreamHandler = SpringContextUtil.getBean(JsonMessageStreamHandler.class);
        
        //3.调用测试方法
        Flux<String> testFlux = jsonMessageStreamHandler.testToolCallRealTime();
        
        return testFlux
                .map(chunk -> {
                    // 将内容包装成JSON对象
                    Map<String, String> wrapper = Map.of("d", chunk);
                    String jsonData = JSONUtil.toJsonStr(wrapper);
                    return ServerSentEvent.<String>builder()
                            .data(jsonData)
                            .build();
                })
                .concatWith(Flux.just(ServerSentEvent.<String>builder()
                        .event("done")
                        .data("")
                        .build()));
    }



    /**
     * 应用部署
     *
     * @param appDeployRequest 部署请求
     * @param request          请求
     * @return 部署 URL
     */
    @Operation(summary = "部署应用", description = "部署应用")
    @PostMapping("/deploy")
    public BaseResponse<String> deployApp(@RequestBody AppDeployRequest appDeployRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(appDeployRequest == null, ErrorCode.PARAMS_ERROR);
        Long appId = appDeployRequest.getAppId();
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用 ID 不能为空");
        // 获取当前登录用户
        User loginUser = userService.getLoginUser(request);
        // 调用服务部署应用
        String deployUrl = appService.deployApp(appId, loginUser);
        return ResultUtils.success(deployUrl);
    }


    /**
     * 下载应用代码
     *
     * @param appId    应用ID
     * @param request  请求
     * @param response 响应
     */
    @GetMapping("/download/{appId}")
    public void downloadAppCode(@PathVariable Long appId,
                                HttpServletRequest request,
                                HttpServletResponse response) {
        //1.基础校验
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用ID不能为空");
        //2.查询应用信息
        App app = appService.getAppById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在");
        //3.权限校验
        if (!appService.isAppBelongToUser(app, userService.getLoginUser(request).getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        //4.获取项目类型并拼接项目所在的路径
        String codeGenType = app.getCodeGenType();
        String projectDirPath = AppConstant.CODE_OUTPUT_ROOT_DIR + File.separator + codeGenType +"_" + appId;;
        //5.调用下载服务
        projectDownloadService.projectCodeDownload(projectDirPath, app.getAppName(),response);
    }

}
