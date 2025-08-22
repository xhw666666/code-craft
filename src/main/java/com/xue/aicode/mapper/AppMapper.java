package com.xue.aicode.mapper;

import com.mybatisflex.core.BaseMapper;
import com.xue.aicode.entity.app.App;
import org.apache.ibatis.annotations.Mapper;

/**
 * 应用 映射层。
 *
 * @author xuehw
 * @since 2025-08-13
 */
@Mapper  // 必须添加此注解
public interface AppMapper extends BaseMapper<App> {

}
