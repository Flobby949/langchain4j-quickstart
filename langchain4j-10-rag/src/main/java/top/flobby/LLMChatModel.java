package top.flobby;

import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;

import java.time.Duration;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description : 大模型配置
 * @create : 2025-08-25 16:34
 **/

public class LLMChatModel {

    private StreamingChatModel streamingChatModel;

    // 持有自身的静态实例
    private static LLMChatModel instance;

    private LLMChatModel() {
        this.streamingChatModel = OpenAiStreamingChatModel.builder()
                .apiKey(System.getProperty("OPENAI_API_KEY"))
                .baseUrl(System.getProperty("OPENAI_BASE_URL"))
                .modelName(System.getProperty("OPENAI_MODEL"))
                .timeout(Duration.ofSeconds(60))
                .build();
    }

    // 懒汉式单例，线程不安全版本
    public static LLMChatModel getInstance() {
        if (instance == null) {
            instance = new LLMChatModel();
        }
        return instance;
    }

    public StreamingChatModel getStreamingChatModel() {
        return streamingChatModel;
    }
}

