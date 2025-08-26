package top.flobby.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description :
 * @create : 2025-08-26 15:06
 **/

public class CaffeineCacheMemoryStore implements ChatMemoryStore {

    private Cache<String, String> chatMessageCache = Caffeine.newBuilder()
            .maximumSize(100)
            .expireAfterWrite(60 * 5, TimeUnit.SECONDS)
            .recordStats()
            .build();

    private static final String MEMORY_PREFIX = "chat_memory_";

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        String key = MEMORY_PREFIX + memoryId;
        String messageCache = chatMessageCache.getIfPresent(key);
        return ChatMessageDeserializer.messagesFromJson(messageCache);
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> list) {
        String key = MEMORY_PREFIX + memoryId;
        chatMessageCache.put(key, ChatMessageSerializer.messagesToJson(list));
    }

    @Override
    public void deleteMessages(Object memoryId) {
        String key = MEMORY_PREFIX + memoryId;
        chatMessageCache.invalidate(key);
    }

    /**
     * 获取所有缓存内容的字符串表示
     * @return 所有缓存内容
     */
    public String getAllCachedContent() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 缓存内容 ===\n");
        sb.append("缓存大小: ").append(chatMessageCache.estimatedSize()).append("\n");
        sb.append("缓存统计: ").append(chatMessageCache.stats().toString()).append("\n");
        sb.append("--- 详细内容 ---\n");

        for (String key : chatMessageCache.asMap().keySet()) {
            String value = chatMessageCache.getIfPresent(key);
            sb.append("键: ").append(key).append("\n");
            sb.append("值: ").append(value).append("\n");
            sb.append("---\n");
        }

        if (chatMessageCache.estimatedSize() == 0) {
            sb.append("缓存为空\n");
        }

        return sb.toString();
    }

}
