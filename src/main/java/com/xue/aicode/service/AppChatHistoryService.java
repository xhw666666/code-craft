package com.xue.aicode.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import com.xue.aicode.entity.app.AppChatHistory;
import com.xue.aicode.entity.user.User;
import com.xue.aicode.model.dto.app.AppChatHistoryAddRequest;
import com.xue.aicode.model.dto.app.AppChatHistoryQueryRequest;
import com.xue.aicode.model.vo.app.AppChatHistoryVO;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 对话历史 服务层。
 *
 * @author xuehw
 * @since 2025-08-13
 */
public interface AppChatHistoryService extends IService<AppChatHistory> {

    /**
     * 添加对话历史
     *
     * @param appChatHistoryAddRequest 对话历史添加请求
     * @param request               HTTP请求
     * @return 新对话历史 id
     */
    long addChatHistory(AppChatHistoryAddRequest appChatHistoryAddRequest, HttpServletRequest request);

    /**
     * 根据 id 获取对话历史
     *
     * @param id 对话历史id
     * @return 对话历史信息
     */
    AppChatHistory getChatHistoryById(Long id);

    /**
     * 根据 id 获取对话历史VO
     *
     * @param id 对话历史id
     * @return 对话历史VO信息
     */
    AppChatHistoryVO getChatHistoryVOById(Long id);

    /**
     * 删除对话历史
     *
     * @param id      对话历史id
     * @param request HTTP请求
     * @return 是否成功
     */
    boolean deleteChatHistory(Long id, HttpServletRequest request);

    /**
     * 根据应用id删除所有对话历史
     *
     * @param appId 应用id
     * @return 是否成功
     */
    boolean deleteChatHistoryByAppId(Long appId);

    /**
     * 分页获取应用的对话历史（仅应用创建者和管理员可见）
     *
     * @param appId               应用id
     * @return 分页结果
     */
    Page<AppChatHistory> listAppChatHistoryByPage(Long appId, int pageSize,
                                                  LocalDateTime lastCreateTime,
                                                  User loginUser);
    /**
     * 分页获取对话历史列表（管理员）
     *
     * @param appChatHistoryQueryRequest 查询请求
     * @return 分页结果
     */
    Page<AppChatHistoryVO> listChatHistoryByPage(AppChatHistoryQueryRequest appChatHistoryQueryRequest);

    /**
     * 获取对话历史VO
     *
     * @param appChatHistory 对话历史实体
     * @return 对话历史VO
     */
    AppChatHistoryVO getChatHistoryVO(AppChatHistory appChatHistory);

    /**
     * 获取对话历史VO列表
     *
     * @param appChatHistoryList 对话历史实体列表
     * @return 对话历史VO列表
     */
    List<AppChatHistoryVO> getChatHistoryVOList(List<AppChatHistory> appChatHistoryList);

    /**
     * 获取查询包装器
     *
     * @param appChatHistoryQueryRequest 查询请求
     * @return 查询包装器
     */
    QueryWrapper getQueryWrapper(AppChatHistoryQueryRequest appChatHistoryQueryRequest);

    /**
     * 验证对话历史是否属于当前用户或用户是管理员
     *
     * @param appChatHistory 对话历史
     * @param userId      用户id
     * @param userRole    用户角色
     * @return 是否有权限
     */
    boolean hasPermission(AppChatHistory appChatHistory, Long userId, String userRole);

    /**
     * 保存用户消息
     *
     * @param appId  应用id
     * @param message 消息内容
     * @param userId 用户id
     * @return 对话历史id
     */
    long saveUserMessage(Long appId, String message, Long userId);

    /**
     * 保存AI消息
     *
     * @param appId  应用id
     * @param message 消息内容
     * @param userId 用户id
     * @return 对话历史id
     */
    long saveAiMessage(Long appId, String message, Long userId);

    /**
     * 保存错误消息
     *
     * @param appId  应用id
     * @param message 错误信息
     * @param userId 用户id
     * @return 对话历史id
     */
    long saveErrorMessage(Long appId, String message, Long userId);

    int loadChatHistoryToMemory(Long appId, MessageWindowChatMemory chatMemory, int maxCount);
}
