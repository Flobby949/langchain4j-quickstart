package top.flobby;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description :
 * @create : 2025-08-26 15:16
 **/

public interface ChatAssistant {

    Flux<String> chat(@MemoryId int memoryId, @UserMessage String message);

}
