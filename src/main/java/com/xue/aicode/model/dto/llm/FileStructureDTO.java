package com.xue.aicode.model.dto.llm;

import lombok.Data;

import java.util.List;

/**
 * 文件结构DTO
 * 用于表示文件树结构
 */
@Data
public class FileStructureDTO {
    
    /**
     * 文件名或目录名
     */
    private String name;
    
    /**
     * 文件路径（相对于项目根目录）
     */
    private String path;
    
    /**
     * 是否为目录
     */
    private Boolean isDirectory;
    
    /**
     * 文件内容（仅文件有内容，目录为空）
     */
    private String content;
    
    /**
     * 文件大小（字节）
     */
    private Long size;
    
    /**
     * 子文件/目录列表（仅目录有此字段）
     */
    private List<FileStructureDTO> children;
    
    /**
     * 文件类型（扩展名）
     */
    private String fileType;
    
    /**
     * 是否可编辑（代码文件可编辑）
     */
    private Boolean editable;
}
