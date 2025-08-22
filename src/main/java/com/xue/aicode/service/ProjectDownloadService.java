package com.xue.aicode.service;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-21 14:28
 * @description :
 */
public interface ProjectDownloadService {
    void projectCodeDownload(String projectPath, String zipName, HttpServletResponse response);
}
