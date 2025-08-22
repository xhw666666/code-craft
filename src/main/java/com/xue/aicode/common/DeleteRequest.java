package com.xue.aicode.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 删除请求包装类
 */
@Data
public class DeleteRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * ids（批量删除）
     */
    private List<Long> ids;

    private static final long serialVersionUID = 1L;
}