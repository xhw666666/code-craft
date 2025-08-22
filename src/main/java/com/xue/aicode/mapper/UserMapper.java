package com.xue.aicode.mapper;

import com.mybatisflex.core.BaseMapper;
import com.xue.aicode.entity.user.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 映射层。
 *
 * @author xuehw
 * @since 2025-08-13
 */
@Mapper  // 必须添加此注解
public interface UserMapper extends BaseMapper<User> {

}
