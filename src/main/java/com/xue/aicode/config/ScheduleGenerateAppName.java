package com.xue.aicode.config;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.xue.aicode.entity.app.App;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.exception.ThrowUtils;
import com.xue.aicode.service.AiCodeGeneratorService;
import com.xue.aicode.service.AppService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDate;
import java.util.List;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-21 15:39
 * @description :
 */
@Configuration
@EnableScheduling
@Slf4j
public class ScheduleGenerateAppName {
    //写一个定时检查App的名字是否存在的方法，若不存在则调用大模型添加名字
    @Resource
    private AppService appService;

    @Resource
    AiCodeGeneratorService aiCodeNameGeneratorService;
    @Scheduled(cron = "0 0 2 * * ?")
    public void checkAppName() {
        QueryWrapper queryWrapper = getQueryWrapper();
        List<App> list = appService.list(queryWrapper);
        for (App app : list) {
            if(StrUtil.isBlank(app.getAppName())){
                String nameByPrompt = aiCodeNameGeneratorService.generateNameByPrompt(app.getInitPrompt());
                app.setAppName(nameByPrompt);
            }
        }
        boolean updated = appService.updateBatch(list);
        if(!updated){
            log.info("定时任务更新名称服务失败!更新时间 : {}", LocalDate.now());
        }
        ThrowUtils.throwIf(!updated, ErrorCode.SYSTEM_ERROR, "定时任务更新名称服务异常");
    }
    private QueryWrapper getQueryWrapper() {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.select("id","appName","initPrompt");
        return queryWrapper;
    }
}
