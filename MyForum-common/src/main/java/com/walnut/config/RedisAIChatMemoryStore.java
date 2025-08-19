package com.walnut.config;

import com.walnut.constent.RedisConstant;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @Author walnut
 * @Date 2025/8/11 16:43
 */

@Repository
public class RedisAIChatMemoryStore implements ChatMemoryStore {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {

        String s = stringRedisTemplate.opsForValue().get(RedisConstant.AI_CHAT_MEMORY_KEY + memoryId);
        //把json字符串转化成List<ChatMessage>
        List<ChatMessage> chatMessages = ChatMessageDeserializer.messagesFromJson(s);
        return chatMessages;
    }

    @Override
    public void updateMessages(Object o, List<ChatMessage> list) {

        //将会话对象转成json
        String s = ChatMessageSerializer.messagesToJson(list);
        //存入redis,过期时间为1天
        stringRedisTemplate.opsForValue().set(RedisConstant.AI_CHAT_MEMORY_KEY + o, s, 1,TimeUnit.DAYS);

    }

    @Override
    public void deleteMessages(Object o) {
        stringRedisTemplate.delete(RedisConstant.AI_CHAT_MEMORY_KEY + o);
    }
}
