package top.flobby;

import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description : 大模型配置
 * @create : 2025-08-25 16:34
 **/

public class LLMChatModel {

    private EmbeddingModel embeddingModel;
    private StreamingChatModel streamingChatModel;

    // 持有自身的静态实例
    private static LLMChatModel instance;

    private LLMChatModel() {
        this.embeddingModel = OpenAiEmbeddingModel.builder()
                .apiKey(System.getProperty("EMBED_OPENAI_API_KEY"))
                .baseUrl(System.getProperty("EMBED_OPENAI_BASE_URL"))
                .modelName(System.getProperty("EMBED_OPENAI_MODEL"))
                .build();
        this.streamingChatModel = OpenAiStreamingChatModel.builder()
                .apiKey(System.getProperty("OPENAI_API_KEY"))
                .baseUrl(System.getProperty("OPENAI_BASE_URL"))
                .modelName(System.getProperty("OPENAI_MODEL"))
                .build();
    }

    // 懒汉式单例，线程不安全版本
    public static LLMChatModel getInstance() {
        if (instance == null) {
            instance = new LLMChatModel();
        }
        return instance;
    }

    public EmbeddingModel getEmbeddingModel() {
        return embeddingModel;
    }

    public StreamingChatModel getStreamingChatModel() {
        return streamingChatModel;
    }
}

