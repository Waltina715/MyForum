package com.walnut.service;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import reactor.core.publisher.Flux;

/**
 * @Author walnut
 * @Date 2025/8/11 15:30
 * @说明 基于langchain4j的服务层
 */


@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,//手动注入,
        chatModel = "openAiChatModel",
        streamingChatModel = "openAiStreamingChatModel",
        chatMemoryProvider = "chatMemoryProvider"
)
public interface AIForumService {


    /**
     * 非流式调用
     * @param message
     * @return
     */
    public String chat(String message);


    /**
     * 流式调用
     * @param message
     * @return
     */
    @SystemMessage(fromResource = "system.txt")
    public Flux<String> chatByStream(String message);


    /**
     * 流式调用（实现会话隔离和持久化）
     * @param message
     * @return
     */
    public Flux<String> chatMemoryByStream(@MemoryId String memoryId, @UserMessage String message);


    /**
     * 总结帖子内容
     * @param message
     * @return
     */
    @SystemMessage(fromResource = "system.txt")
    public String summary(String message);
}
