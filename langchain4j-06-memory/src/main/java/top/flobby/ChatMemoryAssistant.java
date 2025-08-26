package top.flobby;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description :
 * @create : 2025-08-26 10:40
 **/

public interface ChatMemoryAssistant {

    Flux<String> chat(@MemoryId int memoryId, @UserMessage List<ChatMessage> prompt);

}
