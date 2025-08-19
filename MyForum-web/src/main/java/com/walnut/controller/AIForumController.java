package com.walnut.controller;

import com.walnut.pojo.result.Result;
import com.walnut.service.AIForumService;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * @Author walnut
 * @Date 2025/8/11 15:40
 */

@RestController
@RequestMapping("/ai")
public class AIForumController {

    @Resource
    private AIForumService aiForumService;


    /**
     * 根据用户帖子内容，用ai总结
     * @param message
     * @return
     */
    @GetMapping("/summaryForum")
    public Result<String> summaryForum(String message) {
        String summary = aiForumService.summary(message);
        return Result.success(summary);
    }


//    @GetMapping("/chat")
//    public String chat(String message) {
//        return aiForumService.chat(message);
//    }
//
//
//    @GetMapping("/stream")
//    public Flux<String> chatByStream(String message){
//        Flux<String> result = aiForumService.chatByStream(message);
//        return result;
//    }
//
//

    /**
     * 用户上下文对话
     * @param id
     * @param message
     * @return
     */
    @GetMapping("/streamMemory")
    public Flux<String> chatByStreamMemory(String id,String message){
        Flux<String> result = aiForumService.chatMemoryByStream(id,message);
        return result;
    }

}
