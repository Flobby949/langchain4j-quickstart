package top.flobby;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description :
 * @create : 2025-08-26 17:39
 **/

public interface RagAssistant {


    @SystemMessage("请你根据向量数据库中的相似答案回答用户的问题，并告知用户相似匹配度，如果没有符合条件的结果，告知用户‘在知识库中未查询到相关内容’，不要自由发挥")
    Flux<String> chat(@UserMessage String prompt);

}
