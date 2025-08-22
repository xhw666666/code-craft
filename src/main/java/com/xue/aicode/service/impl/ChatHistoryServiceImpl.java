package com.xue.aicode.service.impl;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.xue.aicode.constant.UserConstant;
import com.xue.aicode.entity.app.App;
import com.xue.aicode.entity.ChatHistory;
import com.xue.aicode.entity.user.User;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.exception.ThrowUtils;
import com.xue.aicode.mapper.ChatHistoryMapper;
import com.xue.aicode.model.dto.chat.ChatHistoryAddRequest;
import com.xue.aicode.model.dto.chat.ChatHistoryQueryRequest;
import com.xue.aicode.model.enums.MessageTypeEnum;
import com.xue.aicode.model.vo.ChatHistoryVO;
import com.xue.aicode.service.AppService;
import com.xue.aicode.service.ChatHistoryService;
import com.xue.aicode.service.UserService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 对话历史 服务实现类。
 *
 * @author xuehw
 * @since 2025-08-13
 */
@Slf4j
@Service
public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryMapper, ChatHistory> implements ChatHistoryService {

    @Resource
    private UserService userService;

    @Resource
    @Lazy
    private AppService appService;

    @Override
    public long addChatHistory(ChatHistoryAddRequest chatHistoryAddRequest, HttpServletRequest request) {
        if (chatHistoryAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ChatHistory chatHistory = new ChatHistory();
        BeanUtils.copyProperties(chatHistoryAddRequest, chatHistory);
        // 校验参数
        validChatHistory(chatHistory, true);
        // 获取当前登录用户
        User loginUser = userService.getLoginUser(request);
        chatHistory.setUserId(loginUser.getId());
        chatHistory.setCreateTime(LocalDateTime.now());
        chatHistory.setUpdateTime(LocalDateTime.now());
        boolean result = this.save(chatHistory);
        if (!result) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }
        return chatHistory.getId();
    }

    @Override
    public ChatHistory getChatHistoryById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return this.getById(id);
    }

    @Override
    public ChatHistoryVO getChatHistoryVOById(Long id) {
        ChatHistory chatHistory = this.getChatHistoryById(id);
        return this.getChatHistoryVO(chatHistory);
    }

    @Override
    public boolean deleteChatHistory(Long id, HttpServletRequest request) {
        ChatHistory chatHistory = this.getChatHistoryById(id);
        if (chatHistory == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        // 获取当前登录用户
        User loginUser = userService.getLoginUser(request);
        // 校验权限
        if (!hasPermission(chatHistory, loginUser.getId(), loginUser.getUserRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        return this.removeById(id);
    }

    @Override
    public boolean deleteChatHistoryByAppId(Long appId) {
        if (appId == null || appId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where("appId", appId);
        return this.remove(queryWrapper);
    }

    @Override
    public Page<ChatHistory> listAppChatHistoryByPage(Long appId, int pageSize,
                                                      LocalDateTime lastCreateTime,
                                                      User loginUser) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用ID不能为空");
        ThrowUtils.throwIf(pageSize <= 0 || pageSize > 50, ErrorCode.PARAMS_ERROR, "页面大小必须在1-50之间");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);
        // 验证权限：只有应用创建者和管理员可以查看
        App app = appService.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在");
        boolean isAdmin = UserConstant.ADMIN_ROLE.equals(loginUser.getUserRole());
        boolean isCreator = app.getUserId().equals(loginUser.getId());
        ThrowUtils.throwIf(!isAdmin && !isCreator, ErrorCode.NO_AUTH_ERROR, "无权查看该应用的对话历史");
        // 构建查询条件
        ChatHistoryQueryRequest queryRequest = new ChatHistoryQueryRequest();
        queryRequest.setAppId(appId);
        queryRequest.setLastCreateTime(lastCreateTime);
        QueryWrapper queryWrapper = this.getQueryWrapper(queryRequest);
        // 查询数据
        return this.page(Page.of(1, pageSize), queryWrapper);
    }



    @Override
    public Page<ChatHistoryVO> listChatHistoryByPage(ChatHistoryQueryRequest chatHistoryQueryRequest) {
        long current = chatHistoryQueryRequest.getPageNum();
        long size = chatHistoryQueryRequest.getPageSize();
        ThrowUtils.throwIf(size <= 0, ErrorCode.PARAMS_ERROR, "参数有误");
        ThrowUtils.throwIf(current < 0, ErrorCode.PARAMS_ERROR, "参数有误");
        Page<ChatHistory> chatHistoryPage = this.page(new Page<>(current, size), getQueryWrapper(chatHistoryQueryRequest));
        return this.getChatHistoryVOPage(chatHistoryPage);
    }

    @Override
    public ChatHistoryVO getChatHistoryVO(ChatHistory chatHistory) {
        if (chatHistory == null) {
            return null;
        }
        ChatHistoryVO chatHistoryVO = new ChatHistoryVO();
        BeanUtils.copyProperties(chatHistory, chatHistoryVO);
        // 设置消息类型文本
        MessageTypeEnum messageTypeEnum = MessageTypeEnum.getEnumByValue(chatHistory.getMessageType());
        if (messageTypeEnum != null) {
            chatHistoryVO.setMessageTypeText(messageTypeEnum.getText());
        }
        return chatHistoryVO;
    }

    @Override
    public List<ChatHistoryVO> getChatHistoryVOList(List<ChatHistory> chatHistoryList) {
        if (chatHistoryList == null) {
            return null;
        }
        return chatHistoryList.stream().map(this::getChatHistoryVO).collect(Collectors.toList());
    }

    /**
     * 获取查询包装类
     *
     * @param chatHistoryQueryRequest
     * @return
     */
    @Override
    public QueryWrapper getQueryWrapper(ChatHistoryQueryRequest chatHistoryQueryRequest) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        if (chatHistoryQueryRequest == null) {
            return queryWrapper;
        }
        Long id = chatHistoryQueryRequest.getId();
        String message = chatHistoryQueryRequest.getMessage();
        String messageType = chatHistoryQueryRequest.getMessageType();
        Long appId = chatHistoryQueryRequest.getAppId();
        Long userId = chatHistoryQueryRequest.getUserId();
        LocalDateTime lastCreateTime = chatHistoryQueryRequest.getLastCreateTime();
        String sortField = chatHistoryQueryRequest.getSortField();
        String sortOrder = chatHistoryQueryRequest.getSortOrder();
        // 拼接查询条件
        queryWrapper.eq("id", id)
                .like("message", message)
                .eq("messageType", messageType)
                .eq("appId", appId)
                .eq("userId", userId);
        // 游标查询逻辑 - 只使用 createTime 作为游标
        if (lastCreateTime != null) {
            queryWrapper.lt("createTime", lastCreateTime);
        }
        // 排序
        if (StrUtil.isNotBlank(sortField)) {
            queryWrapper.orderBy(sortField, "ascend".equals(sortOrder));
        } else {
            // 默认按创建时间降序排列
            queryWrapper.orderBy("createTime", false);
        }
        return queryWrapper;
    }


    @Override
    public boolean hasPermission(ChatHistory chatHistory, Long userId, String userRole) {
        if (chatHistory == null) {
            return false;
        }
        // 管理员有所有权限
        if (UserConstant.ADMIN_ROLE.equals(userRole)) {
            return true;
        }
        // 用户只能操作自己的对话历史
        return chatHistory.getUserId().equals(userId);
    }

    @Override
    public long saveUserMessage(Long appId, String message, Long userId) {
        return saveMessage(appId, message, MessageTypeEnum.USER.getValue(), userId);
    }

    @Override
    public long saveAiMessage(Long appId, String message, Long userId) {
        return saveMessage(appId, message, MessageTypeEnum.AI.getValue(), userId);
    }

    @Override
    public long saveErrorMessage(Long appId, String message, Long userId) {
        return saveMessage(appId, message, MessageTypeEnum.ERROR.getValue(), userId);
    }

    /**
     * 保存消息的通用方法
     */
    private long saveMessage(Long appId, String message, String messageType, Long userId) {
        if (appId == null || appId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "应用ID不能为空");
        }
        if (StrUtil.isBlank(message)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "消息内容不能为空");
        }
        if (userId == null || userId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户ID不能为空");
        }
        
        ChatHistory chatHistory = ChatHistory.builder()
                .appId(appId)
                .message(message)
                .messageType(messageType)
                .userId(userId)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        
        boolean result = this.save(chatHistory);
        if (!result) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "保存消息失败");
        }
        return chatHistory.getId();
    }

    /**
     * 校验对话历史
     */
    public void validChatHistory(ChatHistory chatHistory, boolean add) {
        if (chatHistory == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String message = chatHistory.getMessage();
        String messageType = chatHistory.getMessageType();
        Long appId = chatHistory.getAppId();
        
        // 创建时，所有参数都不能为空
        if (add) {
            if (StrUtil.isBlank(message)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "消息内容不能为空");
            }
            if (StrUtil.isBlank(messageType)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "消息类型不能为空");
            }
            if (appId == null || appId <= 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "应用ID不能为空");
            }
        }
        
        // 校验消息类型
        if (StrUtil.isNotBlank(messageType)) {
            MessageTypeEnum messageTypeEnum = MessageTypeEnum.getEnumByValue(messageType);
            if (messageTypeEnum == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "消息类型不合法");
            }
        }
        
        // 校验应用是否存在
        if (appId != null && appId > 0) {
            App app = appService.getAppById(appId);
            if (app == null) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "应用不存在");
            }
        }
    }

    /**
     * 获取对话历史VO分页对象
     */
    private Page<ChatHistoryVO> getChatHistoryVOPage(Page<ChatHistory> chatHistoryPage) {
        List<ChatHistoryVO> chatHistoryVOList = this.getChatHistoryVOList(chatHistoryPage.getRecords());
        Page<ChatHistoryVO> chatHistoryVOPage = new Page<>(chatHistoryPage.getPageNumber(), chatHistoryPage.getPageSize(), chatHistoryPage.getTotalRow());
        chatHistoryVOPage.setRecords(chatHistoryVOList);
        return chatHistoryVOPage;
    }

    @Override
    public int loadChatHistoryToMemory(Long appId, MessageWindowChatMemory chatMemory, int maxCount){
        //从数据库中加载聊天聊天信息到redis中
        QueryWrapper queryWrapper = QueryWrapper
                .create()
                .eq(ChatHistory::getId, appId)
                .orderBy(ChatHistory::getCreateTime, false)
                .limit(1, maxCount);
        List<ChatHistory> chatHistoryList = this.list(queryWrapper);
        if(chatHistoryList.isEmpty()){
            return 0;
        }
        //反转列表
        List<ChatHistory> reversedChatHistoryList = chatHistoryList.reversed();
        //按时间顺序添加到缓存中
        AtomicInteger loadedCount = new AtomicInteger();
        //清除缓存
        chatMemory.clear();
        reversedChatHistoryList.forEach(chatHistory -> {
            if(chatHistory.getMessageType().equals(MessageTypeEnum.USER.getValue())){
                chatMemory.add(UserMessage.from(chatHistory.getMessage()));
                loadedCount.getAndIncrement();
            }
            else if(chatHistory.getMessageType().equals(MessageTypeEnum.AI.getValue())){
                chatMemory.add(AiMessage.from(chatHistory.getMessage()));
                loadedCount.getAndIncrement();
            }
        });
        log.info("加载了{}条聊天记录到缓存中", loadedCount);
        return loadedCount.get();
    }

}
