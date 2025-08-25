package top.flobby.service;

import dev.langchain4j.service.spring.AiService;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description : 自定义
 * @create : 2025-08-25 17:01
 **/

@AiService
public interface ChatAssistant {

    /**
     * langchain4j封装后的聊天接口
     *
     * @param question 问题
     * @return {@link String }
     */
    String chat(String question);

}
