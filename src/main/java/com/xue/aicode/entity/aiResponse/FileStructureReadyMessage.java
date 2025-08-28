package com.xue.aicode.entity.aiResponse;

import lombok.Data;

/**
 * 文件结构准备就绪消息
 */
@Data
public class FileStructureReadyMessage {
    
    /**
     * 消息类型
     */
    private String type = "file_structure_ready";
    
    /**
     * 项目路径
     */
    private String projectPath;
    
    /**
     * 应用ID
     */
    private Long appId;
    
    /**
     * 代码生成类型
     */
    private String codeGenType;
    
    public FileStructureReadyMessage(String projectPath, Long appId, String codeGenType) {
        this.projectPath = projectPath;
        this.appId = appId;
        this.codeGenType = codeGenType;
    }
}
