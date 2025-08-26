package top.flobby;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description : 无记忆对话助手
 * @create : 2025-08-26 11:05
 **/

public interface ChatNoMemoryAssistant {
    
    Flux<String> chat(@UserMessage List<ChatMessage> messages);
    
}
