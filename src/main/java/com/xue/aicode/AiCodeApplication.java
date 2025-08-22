package com.xue.aicode;

import dev.langchain4j.community.store.embedding.redis.spring.RedisEmbeddingStoreAutoConfiguration;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 主程序入口
 */
//@SpringBootApplication
/**
 * 这是关键参数，它的作用是：
 * 暴露当前代理对象：将当前正在执行的代理对象暴露到AopContext中
 * 解决自调用问题：允许在同一个类的方法内部调用其他方法时，也能触发AOP切面
 */
@EnableAspectJAutoProxy(exposeProxy = true)
@SpringBootApplication(exclude = {RedisEmbeddingStoreAutoConfiguration.class})
public class AiCodeApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiCodeApplication.class, args);
    }
    @PostConstruct
    public void debug() {
        System.out.println("StreamingChatModel class loader: " + StreamingChatModel.class.getClassLoader());
        System.out.println("OpenAiStreamingChatModel class loader: " + OpenAiStreamingChatModel.class.getClassLoader());
        System.out.println("Is assignable: " + StreamingChatModel.class.isAssignableFrom(OpenAiStreamingChatModel.class));
    }
}
