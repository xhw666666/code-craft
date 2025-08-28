package com.xue.aicode.controller;

import com.mybatisflex.core.paginate.Page;
import com.xue.aicode.annotation.AuthCheck;
import com.xue.aicode.common.BaseResponse;
import com.xue.aicode.common.DeleteRequest;
import com.xue.aicode.common.ResultUtils;
import com.xue.aicode.constant.UserConstant;
import com.xue.aicode.entity.app.AppChatHistory;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.exception.ThrowUtils;
import com.xue.aicode.model.dto.app.AppChatHistoryQueryRequest;
import com.xue.aicode.model.vo.app.AppChatHistoryVO;
import com.xue.aicode.service.AppChatHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 对话管理 控制层。
 *
 * @author xuehw
 * @since 2025-08-19
 */
@Tag(name = "对话管理", description = "管理员对话历史管理操作")
@RestController
@RequestMapping("/chat/manage")
public class ChatManageController {

    @Resource
    private AppChatHistoryService appChatHistoryService;

    /**
     * 管理员分页获取对话历史列表
     */
    @Operation(summary = "管理员分页获取对话历史列表", description = "管理员分页获取所有对话历史，支持条件查询")
    @ApiResponse(responseCode = "200", description = "获取成功", 
                content = @Content(schema = @Schema(implementation = Page.class)))
    @PostMapping("/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<AppChatHistoryVO>> listChatHistoryByPage(@RequestBody AppChatHistoryQueryRequest appChatHistoryQueryRequest) {
        ThrowUtils.throwIf(appChatHistoryQueryRequest == null, ErrorCode.PARAMS_ERROR);
        Page<AppChatHistoryVO> chatHistoryVOPage = appChatHistoryService.listChatHistoryByPage(appChatHistoryQueryRequest);
        return ResultUtils.success(chatHistoryVOPage);
    }

    /**
     * 管理员根据 id 查看对话历史详情
     */
    @Operation(summary = "管理员查看对话历史详情", description = "管理员根据对话历史ID查看详细信息")
    @ApiResponse(responseCode = "200", description = "获取成功", 
                content = @Content(schema = @Schema(implementation = AppChatHistory.class)))
    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<AppChatHistory> getChatHistoryById(long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        AppChatHistory appChatHistory = appChatHistoryService.getById(id);
        ThrowUtils.throwIf(appChatHistory == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(appChatHistory);
    }

    /**
     * 管理员删除对话历史
     */
    @Operation(summary = "管理员删除对话历史", description = "管理员删除任意对话历史")
    @ApiResponse(responseCode = "200", description = "删除成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteChatHistory(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = appChatHistoryService.removeById(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 管理员批量删除对话历史
     */
    @Operation(summary = "管理员批量删除对话历史", description = "管理员批量删除对话历史")
    @ApiResponse(responseCode = "200", description = "删除成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/batch/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> batchDeleteChatHistory(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getIds() == null || deleteRequest.getIds().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = appChatHistoryService.removeByIds(deleteRequest.getIds());
        return ResultUtils.success(result);
    }

    /**
     * 管理员根据应用id删除所有对话历史
     */
    @Operation(summary = "管理员删除应用的对话历史", description = "管理员删除指定应用的所有对话历史")
    @ApiResponse(responseCode = "200", description = "删除成功", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/delete/by/app")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteChatHistoryByAppId(@RequestParam Long appId) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR);
        boolean result = appChatHistoryService.deleteChatHistoryByAppId(appId);
        return ResultUtils.success(result);
    }
}

