package top.flobby;

import reactor.core.publisher.Flux;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description :
 * @create : 2025-08-26 09:50
 **/

public interface ChatAssistant {
    String chat(String prompt);

    Flux<String> chatFlux(String prompt);
}
