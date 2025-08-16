package com.xue.aicode.controller;

import com.xue.aicode.annotation.AuthCheck;
import com.xue.aicode.common.BaseResponse;
import com.xue.aicode.common.ResultUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Tag(name = "健康检查", description = "系统健康状态检查接口")
@RestController
@RequestMapping("/health")
public class HealthController {

    @Operation(summary = "健康检查", description = "检查系统运行状态")
    @ApiResponse(responseCode = "200", description = "系统正常", 
                content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @GetMapping("/")
    @AuthCheck
    public BaseResponse<String> healthCheck(HttpServletRequest request, HttpSession session) {
        String id = session.getId();
        log.info(String.valueOf(session));
        log.info(String.valueOf(request));
        return ResultUtils.success("data");
    }
}
