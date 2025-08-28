package com.xue.aicode.mapper;

import com.mybatisflex.core.BaseMapper;
import com.xue.aicode.entity.ChatHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 对话历史 映射层。
 *
 * @author xuehw
 * @since 2025-08-27
 */
@Mapper
public interface ChatHistoryMapper extends BaseMapper<ChatHistory> {

}
