package com.xue.aicode;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 主程序入口
 */
@SpringBootApplication
/**
 * 这是关键参数，它的作用是：
 * 暴露当前代理对象：将当前正在执行的代理对象暴露到AopContext中
 * 解决自调用问题：允许在同一个类的方法内部调用其他方法时，也能触发AOP切面
 */
@EnableAspectJAutoProxy(exposeProxy = true)
public class AiCodeApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiCodeApplication.class, args);
    }

}
