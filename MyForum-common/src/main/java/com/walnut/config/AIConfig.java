package com.walnut.config;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author walnut
 * @Date 2025/8/11 16:13
 */

@Configuration
public class AIConfig {


    @Resource
    private RedisAIChatMemoryStore redisAIChatMemoryStore;

    /**
     * 定义会话记忆对象提供者
     * @return
     */
    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        ChatMemoryProvider chatMemoryProvider = new ChatMemoryProvider() {
            @Override
            public ChatMemory get(Object memoryId) {
               return MessageWindowChatMemory.builder()
                       .id(memoryId)//id值
                       .maxMessages(20)//最大会话记录数量
                       .chatMemoryStore(redisAIChatMemoryStore)
                       .build();
            }
        };
        return chatMemoryProvider;
    }


}
