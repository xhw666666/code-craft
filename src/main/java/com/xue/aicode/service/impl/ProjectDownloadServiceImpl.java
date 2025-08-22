package com.xue.aicode.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.exception.ThrowUtils;
import com.xue.aicode.service.ProjectDownloadService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-21 14:31
 * @description :
 */
@Slf4j
@Service
public class ProjectDownloadServiceImpl implements ProjectDownloadService {

    /**
     * 需要过滤的文件和目录名称
     */
    private static final Set<String> IGNORED_NAMES = Set.of(
            "node_modules",
            ".git",
            "dist",
            "build",
            ".DS_Store",
            ".env",
            "target",
            ".mvn",
            ".idea",
            ".vscode"
    );

    /**
     * 需要过滤的文件扩展名
     */
    private static final Set<String> IGNORED_EXTENSIONS = Set.of(
            ".log",
            ".tmp",
            ".cache"
    );

    /**
     * 项目源码下载
     * @param projectPath 将要下载的文件的根目录
     * @param zipName 将要下载的压缩包的名字
     * @param response 响应
     * @return 是否下载成功
     */
    @Override
    public void projectCodeDownload(String projectPath, String zipName, HttpServletResponse response) {
        //1.判断是否为空
        ThrowUtils.throwIf(StrUtil.isBlank(projectPath), ErrorCode.PARAMS_ERROR,"路径不能为空");
        ThrowUtils.throwIf(StrUtil.isBlank(zipName), ErrorCode.PARAMS_ERROR,"文件名不能为空");
        //2.查询目标路径是否存在
        File projectRootDir = new File(projectPath);
        ThrowUtils.throwIf(!projectRootDir.exists(), ErrorCode.NOT_FOUND_ERROR,"目录不存在");
        ThrowUtils.throwIf(!projectRootDir.isDirectory(), ErrorCode.PARAMS_ERROR,"目标路径不是目录");
        //3.设置Http响应头
        log.info("准备下载项目源码，路径: {}, 文件名: {}", projectPath, zipName);
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + zipName +".zip\"");
        //4.过滤文件
        FileFilter fileFilter = file -> isPathAllowed(projectRootDir.toPath(),file.toPath());
        try {
            ZipUtil.zip(response.getOutputStream(), StandardCharsets.UTF_8,false,fileFilter,projectRootDir);
            log.info("项目源码已下载: {}", zipName);
        } catch (IOException e) {
            log.error("项目源码下载失败: {}", zipName, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "项目源码下载失败");
        }
    }

    private boolean isPathAllowed(Path projectRootPath, Path fullPath) {
        Path relativePath = projectRootPath.relativize(fullPath);
        for (Path part : relativePath) {
            String partName = part.toString();
            //检查是否包含在文件名中
            if(IGNORED_NAMES.contains(partName)){
                return false;
            }
            //检查是否包含在扩展名中
            if(IGNORED_EXTENSIONS.contains(partName)){
                return false;
            }
        }
        return true;
    }
}
