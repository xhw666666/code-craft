package com.xue.aicode.config;


import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 应用启动监听器
 * 在应用启动完成后打印配置信息
 */
@Slf4j
@Component
public class ApplicationStartupListener implements ApplicationListener<ApplicationReadyEvent> {

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${server.servlet.context-path:/}")
    private String contextPath;

    @Value("${spring.application.name:codecraft-ai}")
    private String applicationName;

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    @Value("${spring.datasource.username:}")
    private String datasourceUsername;

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        printStartupInfo();
    }

    /**
     * 打印启动信息
     */
    private void printStartupInfo() {
        String baseUrl = "http://localhost:" + serverPort + contextPath;
        
        log.info("==================================================");
        log.info("🚀 {} 启动成功!", applicationName);
        log.info("==================================================");
        log.info("📍 应用信息:");
        log.info("   应用名称: {}", applicationName);
        log.info("   运行环境: {}", activeProfile);
        log.info("   服务端口: {}", serverPort);
        log.info("   上下文路径: {}", contextPath);
        log.info("   基础URL: {}", baseUrl);
        log.info("");
        log.info("📚 API文档:");
        log.info("   Knife4j文档地址: {}/doc.html", baseUrl);
        log.info("   OpenAPI JSON: {}/v3/api-docs", baseUrl);
        log.info("   OpenAPI YAML: {}/v3/api-docs.yaml", baseUrl);
        log.info("");
        log.info("🗄️ 数据库信息:");
        log.info("   数据库URL: {}", maskPassword(datasourceUrl));
        log.info("   数据库用户: {}", datasourceUsername);
        log.info("");
        log.info("🔧 系统信息:");
        log.info("   Java版本: {}", System.getProperty("java.version"));
        log.info("   JVM内存: {}MB", Runtime.getRuntime().maxMemory() / 1024 / 1024);
        log.info("   操作系统: {}", System.getProperty("os.name") + " " + System.getProperty("os.version"));
        log.info("   用户目录: {}", System.getProperty("user.dir"));
        log.info("🎯 首页快速访问:http://localhost:5173");
        log.info("==================================================");
    }



    /**
     * 隐藏数据库密码
     */
    private String maskPassword(String url) {
        if (url == null || url.isEmpty()) {
            return "未配置";
        }
        // 简单的密码隐藏，实际项目中可能需要更复杂的处理
        return url.replaceAll("password=[^&]*", "password=***");
    }
}
