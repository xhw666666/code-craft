package com.xue.aicode.mapper;

import com.mybatisflex.core.BaseMapper;
import com.xue.aicode.entity.chat.Chat;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户对话 映射层。
 *
 * @author xuehw
 * @since 2025-08-13
 */
@Mapper
public interface ChatMapper extends BaseMapper<Chat> {

}
