package com.xue.aicode.controller;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.xue.aicode.annotation.AuthCheck;
import com.xue.aicode.common.BaseResponse;
import com.xue.aicode.common.DeleteRequest;
import com.xue.aicode.common.ResultUtils;
import com.xue.aicode.constant.UserConstant;
import com.xue.aicode.entity.app.AppChatHistory;
import com.xue.aicode.entity.user.User;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.exception.ThrowUtils;
import com.xue.aicode.model.dto.app.AppChatHistoryAddRequest;
import com.xue.aicode.model.dto.app.AppChatHistoryQueryRequest;
import com.xue.aicode.model.vo.app.AppChatHistoryVO;
import com.xue.aicode.service.AppChatHistoryService;
import com.xue.aicode.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 对话历史 控制层。
 *
 * @author xuehw
 * @since 2025-08-13
 */
@Tag(name = "对话历史管理", description = "对话历史的增删改查等操作")
@RestController
@RequestMapping("/chatHistory")
public class AppChatHistoryController {

    @Resource
    private AppChatHistoryService appChatHistoryService;

    @Resource
    private UserService userService;

    /**
     * 添加对话历史
     */
    @Operation(summary = "添加对话历史", description = "添加新的对话历史记录")
    @ApiResponse(responseCode = "200", description = "添加成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/add")
    public BaseResponse<Long> addChatHistory(@RequestBody AppChatHistoryAddRequest appChatHistoryAddRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(appChatHistoryAddRequest == null, ErrorCode.PARAMS_ERROR);
        long chatHistoryId = appChatHistoryService.addChatHistory(appChatHistoryAddRequest, request);
        return ResultUtils.success(chatHistoryId);
    }

    /**
     * 根据 id 获取对话历史
     */
    @Operation(summary = "根据ID获取对话历史", description = "根据对话历史ID获取详细信息")
    @ApiResponse(responseCode = "200", description = "获取成功", 
                content = @Content(schema = @Schema(implementation = AppChatHistory.class)))
    @GetMapping("/get")
    public BaseResponse<AppChatHistory> getChatHistoryById(long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        AppChatHistory appChatHistory = appChatHistoryService.getChatHistoryById(id);
        return ResultUtils.success(appChatHistory);
    }

    /**
     * 根据 id 获取对话历史VO
     */
    @Operation(summary = "根据ID获取对话历史VO", description = "根据对话历史ID获取视图对象")
    @ApiResponse(responseCode = "200", description = "获取成功", 
                content = @Content(schema = @Schema(implementation = AppChatHistoryVO.class)))
    @GetMapping("/get/vo")
    public BaseResponse<AppChatHistoryVO> getChatHistoryVOById(long id) {
        BaseResponse<AppChatHistory> response = getChatHistoryById(id);
        AppChatHistory appChatHistory = response.getData();
        return ResultUtils.success(appChatHistoryService.getChatHistoryVO(appChatHistory));
    }

    /**
     * 删除对话历史
     */
    @Operation(summary = "删除对话历史", description = "用户删除自己的对话历史")
    @ApiResponse(responseCode = "200", description = "删除成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteChatHistory(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = appChatHistoryService.deleteChatHistory(deleteRequest.getId(), request);
        return ResultUtils.success(result);
    }

    /**
     * 分页获取应用的对话历史（仅应用创建者和管理员可见）
     */
    /**
     * 分页查询某个应用的对话历史（游标查询）
     *
     * @param appId          应用ID
     * @param pageSize       页面大小
     * @param lastCreateTime 最后一条记录的创建时间
     * @param request        请求
     * @return 对话历史分页
     */
    @GetMapping("/app/{appId}")
    public BaseResponse<Page<AppChatHistory>> listAppChatHistory(@PathVariable Long appId,
                                                                 @RequestParam(defaultValue = "10") int pageSize,
                                                                 @RequestParam(required = false) LocalDateTime lastCreateTime,
                                                                 HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Page<AppChatHistory> result = appChatHistoryService.listAppChatHistoryByPage(appId, pageSize, lastCreateTime, loginUser);
        return ResultUtils.success(result);
    }


    /**
     * 管理员删除对话历史
     */
    @Operation(summary = "管理员删除对话历史", description = "管理员删除任意对话历史")
    @ApiResponse(responseCode = "200", description = "删除成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/admin/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteChatHistoryByAdmin(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = appChatHistoryService.removeById(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 管理员分页查询所有对话历史
     *
     * @param appChatHistoryQueryRequest 查询请求
     * @return 对话历史分页
     */
    @PostMapping("/admin/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<AppChatHistory>> listAllChatHistoryByPageForAdmin(@RequestBody AppChatHistoryQueryRequest appChatHistoryQueryRequest) {
        ThrowUtils.throwIf(appChatHistoryQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long pageNum = appChatHistoryQueryRequest.getPageNum();
        long pageSize = appChatHistoryQueryRequest.getPageSize();
        // 查询数据
        QueryWrapper queryWrapper = appChatHistoryService.getQueryWrapper(appChatHistoryQueryRequest);
        Page<AppChatHistory> result = appChatHistoryService.page(Page.of(pageNum, pageSize), queryWrapper);
        return ResultUtils.success(result);
    }

    /**
     * 管理员根据 id 查看对话历史详情
     */
    @Operation(summary = "管理员查看对话历史详情", description = "管理员根据对话历史ID查看详细信息")
    @ApiResponse(responseCode = "200", description = "获取成功", 
                content = @Content(schema = @Schema(implementation = AppChatHistory.class)))
    @GetMapping("/admin/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<AppChatHistory> getChatHistoryByIdByAdmin(long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        AppChatHistory appChatHistory = appChatHistoryService.getById(id);
        ThrowUtils.throwIf(appChatHistory == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(appChatHistory);
    }

    /**
     * 保存用户消息
     */
    @Operation(summary = "保存用户消息", description = "保存用户发送的消息")
    @ApiResponse(responseCode = "200", description = "保存成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/save/user/message")
    public BaseResponse<Long> saveUserMessage(@RequestParam Long appId, 
                                             @RequestParam String message, 
                                             HttpServletRequest request) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(message == null || message.trim().isEmpty(), ErrorCode.PARAMS_ERROR);
        
        User loginUser = userService.getLoginUser(request);
        long chatHistoryId = appChatHistoryService.saveUserMessage(appId, message, loginUser.getId());
        return ResultUtils.success(chatHistoryId);
    }

    /**
     * 保存AI消息
     */
    @Operation(summary = "保存AI消息", description = "保存AI回复的消息")
    @ApiResponse(responseCode = "200", description = "保存成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/save/ai/message")
    public BaseResponse<Long> saveAiMessage(@RequestParam Long appId, 
                                           @RequestParam String message, 
                                           HttpServletRequest request) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(message == null || message.trim().isEmpty(), ErrorCode.PARAMS_ERROR);
        
        User loginUser = userService.getLoginUser(request);
        long chatHistoryId = appChatHistoryService.saveAiMessage(appId, message, loginUser.getId());
        return ResultUtils.success(chatHistoryId);
    }

    /**
     * 保存错误消息
     */
    @Operation(summary = "保存错误消息", description = "保存AI回复失败的错误信息")
    @ApiResponse(responseCode = "200", description = "保存成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/save/error/message")
    public BaseResponse<Long> saveErrorMessage(@RequestParam Long appId, 
                                              @RequestParam String message, 
                                              HttpServletRequest request) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(message == null || message.trim().isEmpty(), ErrorCode.PARAMS_ERROR);
        
        User loginUser = userService.getLoginUser(request);
        long chatHistoryId = appChatHistoryService.saveErrorMessage(appId, message, loginUser.getId());
        return ResultUtils.success(chatHistoryId);
    }
}
