package com.xue.aicode.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

/**
 * OpenAPI配置类
 * 配置Knife4j文档信息
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI Code API")
                        .description("AI代码生成平台API文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("xuehw")
                                .email("xuehw@example.com")
                                .url("https://github.com/xuehw"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(Arrays.asList(
                        new Server()
                                .url("http://localhost:8123/api")
                                .description("本地开发环境"),
                        new Server()
                                .url("https://api.aicode.com")
                                .description("生产环境")
                ));
    }
}
