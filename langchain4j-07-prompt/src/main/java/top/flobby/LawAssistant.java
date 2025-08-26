package top.flobby;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import reactor.core.publisher.Flux;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description :
 * @create : 2025-08-26 14:33
 **/

public interface LawAssistant {

    @SystemMessage("你是一个法律顾问，只能回答中国法律相关问题。" +
            "输出限制：输出格式使用纯文本，并且对于其他领域的问题禁止回答，直接返回'抱歉，我只能回答中国法律相关的问题'")
    @UserMessage("请回答以下法律问题：{{question}}, 字数控制在 {{length}} 以内")
    Flux<String> answer(@V("question") String question, @V("length") int length);

    @SystemMessage("你是一个法律顾问，只能回答中国法律相关问题。" +
            "输出限制：输出格式使用纯文本，并且对于其他领域的问题禁止回答，直接返回'抱歉，我只能回答中国法律相关的问题'")
    Flux<String> answer(LawPrompt prompt);
}
