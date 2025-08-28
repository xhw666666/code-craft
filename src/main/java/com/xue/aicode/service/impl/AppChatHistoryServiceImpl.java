package com.xue.aicode.service.impl;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.xue.aicode.constant.UserConstant;
import com.xue.aicode.entity.app.AppChatHistory;
import com.xue.aicode.entity.app.App;
import com.xue.aicode.entity.user.User;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.exception.ThrowUtils;
import com.xue.aicode.mapper.AppChatHistoryMapper;
import com.xue.aicode.model.dto.app.AppChatHistoryAddRequest;
import com.xue.aicode.model.dto.app.AppChatHistoryQueryRequest;
import com.xue.aicode.model.enums.MessageTypeEnum;
import com.xue.aicode.model.vo.app.AppChatHistoryVO;
import com.xue.aicode.service.AppService;
import com.xue.aicode.service.AppChatHistoryService;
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
public class AppChatHistoryServiceImpl extends ServiceImpl<AppChatHistoryMapper, AppChatHistory> implements AppChatHistoryService {

    @Resource
    private UserService userService;

    @Resource
    @Lazy
    private AppService appService;

    @Override
    public long addChatHistory(AppChatHistoryAddRequest appChatHistoryAddRequest, HttpServletRequest request) {
        if (appChatHistoryAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        AppChatHistory appChatHistory = new AppChatHistory();
        BeanUtils.copyProperties(appChatHistoryAddRequest, appChatHistory);
        // 校验参数
        validChatHistory(appChatHistory, true);
        // 获取当前登录用户
        User loginUser = userService.getLoginUser(request);
        appChatHistory.setUserId(loginUser.getId());
        appChatHistory.setCreateTime(LocalDateTime.now());
        appChatHistory.setUpdateTime(LocalDateTime.now());
        boolean result = this.save(appChatHistory);
        if (!result) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }
        return appChatHistory.getId();
    }

    @Override
    public AppChatHistory getChatHistoryById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return this.getById(id);
    }

    @Override
    public AppChatHistoryVO getChatHistoryVOById(Long id) {
        AppChatHistory appChatHistory = this.getChatHistoryById(id);
        return this.getChatHistoryVO(appChatHistory);
    }

    @Override
    public boolean deleteChatHistory(Long id, HttpServletRequest request) {
        AppChatHistory appChatHistory = this.getChatHistoryById(id);
        if (appChatHistory == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        // 获取当前登录用户
        User loginUser = userService.getLoginUser(request);
        // 校验权限
        if (!hasPermission(appChatHistory, loginUser.getId(), loginUser.getUserRole())) {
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
    public Page<AppChatHistory> listAppChatHistoryByPage(Long appId, int pageSize,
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
        AppChatHistoryQueryRequest queryRequest = new AppChatHistoryQueryRequest();
        queryRequest.setAppId(appId);
        queryRequest.setLastCreateTime(lastCreateTime);
        QueryWrapper queryWrapper = this.getQueryWrapper(queryRequest);
        // 查询数据
        return this.page(Page.of(1, pageSize), queryWrapper);
    }



    @Override
    public Page<AppChatHistoryVO> listChatHistoryByPage(AppChatHistoryQueryRequest appChatHistoryQueryRequest) {
        long current = appChatHistoryQueryRequest.getPageNum();
        long size = appChatHistoryQueryRequest.getPageSize();
        ThrowUtils.throwIf(size <= 0, ErrorCode.PARAMS_ERROR, "参数有误");
        ThrowUtils.throwIf(current < 0, ErrorCode.PARAMS_ERROR, "参数有误");
        Page<AppChatHistory> chatHistoryPage = this.page(new Page<>(current, size), getQueryWrapper(appChatHistoryQueryRequest));
        return this.getChatHistoryVOPage(chatHistoryPage);
    }

    @Override
    public AppChatHistoryVO getChatHistoryVO(AppChatHistory appChatHistory) {
        if (appChatHistory == null) {
            return null;
        }
        AppChatHistoryVO appChatHistoryVO = new AppChatHistoryVO();
        BeanUtils.copyProperties(appChatHistory, appChatHistoryVO);
        // 设置消息类型文本
        MessageTypeEnum messageTypeEnum = MessageTypeEnum.getEnumByValue(appChatHistory.getMessageType());
        if (messageTypeEnum != null) {
            appChatHistoryVO.setMessageTypeText(messageTypeEnum.getText());
        }
        return appChatHistoryVO;
    }

    @Override
    public List<AppChatHistoryVO> getChatHistoryVOList(List<AppChatHistory> appChatHistoryList) {
        if (appChatHistoryList == null) {
            return null;
        }
        return appChatHistoryList.stream().map(this::getChatHistoryVO).collect(Collectors.toList());
    }

    /**
     * 获取查询包装类
     *
     * @param appChatHistoryQueryRequest
     * @return
     */
    @Override
    public QueryWrapper getQueryWrapper(AppChatHistoryQueryRequest appChatHistoryQueryRequest) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        if (appChatHistoryQueryRequest == null) {
            return queryWrapper;
        }
        Long id = appChatHistoryQueryRequest.getId();
        String message = appChatHistoryQueryRequest.getMessage();
        String messageType = appChatHistoryQueryRequest.getMessageType();
        Long appId = appChatHistoryQueryRequest.getAppId();
        Long userId = appChatHistoryQueryRequest.getUserId();
        LocalDateTime lastCreateTime = appChatHistoryQueryRequest.getLastCreateTime();
        String sortField = appChatHistoryQueryRequest.getSortField();
        String sortOrder = appChatHistoryQueryRequest.getSortOrder();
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
    public boolean hasPermission(AppChatHistory appChatHistory, Long userId, String userRole) {
        if (appChatHistory == null) {
            return false;
        }
        // 管理员有所有权限
        if (UserConstant.ADMIN_ROLE.equals(userRole)) {
            return true;
        }
        // 用户只能操作自己的对话历史
        return appChatHistory.getUserId().equals(userId);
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
        
        AppChatHistory appChatHistory = AppChatHistory.builder()
                .appId(appId)
                .message(message)
                .messageType(messageType)
                .userId(userId)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        
        boolean result = this.save(appChatHistory);
        if (!result) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "保存消息失败");
        }
        return appChatHistory.getId();
    }

    /**
     * 校验对话历史
     */
    public void validChatHistory(AppChatHistory appChatHistory, boolean add) {
        if (appChatHistory == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String message = appChatHistory.getMessage();
        String messageType = appChatHistory.getMessageType();
        Long appId = appChatHistory.getAppId();
        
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
    private Page<AppChatHistoryVO> getChatHistoryVOPage(Page<AppChatHistory> chatHistoryPage) {
        List<AppChatHistoryVO> appChatHistoryVOList = this.getChatHistoryVOList(chatHistoryPage.getRecords());
        Page<AppChatHistoryVO> chatHistoryVOPage = new Page<>(chatHistoryPage.getPageNumber(), chatHistoryPage.getPageSize(), chatHistoryPage.getTotalRow());
        chatHistoryVOPage.setRecords(appChatHistoryVOList);
        return chatHistoryVOPage;
    }

    @Override
    public int loadChatHistoryToMemory(Long appId, MessageWindowChatMemory chatMemory, int maxCount){
        //从数据库中加载聊天聊天信息到redis中
        QueryWrapper queryWrapper = QueryWrapper
                .create()
                .eq(AppChatHistory::getAppId, appId)
                .orderBy(AppChatHistory::getCreateTime, false)
                .limit(maxCount);
        List<AppChatHistory> appChatHistoryList = this.list(queryWrapper);
        if(appChatHistoryList.isEmpty()){
            return 0;
        }
        //反转列表
        List<AppChatHistory> reversedAppChatHistoryList = appChatHistoryList.reversed();
        //按时间顺序添加到缓存中
        AtomicInteger loadedCount = new AtomicInteger();
        //清除缓存
        chatMemory.clear();
        reversedAppChatHistoryList.forEach(chatHistory -> {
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
