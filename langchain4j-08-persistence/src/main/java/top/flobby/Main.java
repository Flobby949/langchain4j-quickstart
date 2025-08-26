package top.flobby;


import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.memory.chat.TokenWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiTokenCountEstimator;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import io.github.cdimascio.dotenv.Dotenv;
import top.flobby.config.CaffeineCacheMemoryStore;

import java.util.Scanner;

public class Main {

    private static CaffeineCacheMemoryStore memoryStore = new CaffeineCacheMemoryStore();

    public static void main(String[] args) {
        loadEnv();
        LLMChatModel instance = LLMChatModel.getInstance();
        // 记忆持久化
        // 不能放在while循环中创建，保证只有一个聊天对象才可以用对话记忆
        // 按 token 数量记忆
        ChatAssistant chatAssistant = buildTokenWindowMemory(instance, memoryStore);
        while (true) {
            Scanner scanner = new Scanner(System.in);
            System.out.println("请输入你的id：");
            int memoryId = scanner.nextInt();
            System.out.println("请输入你的问题：");
            String prompt = scanner.next();
            if ("quit".equals(prompt)) {
                System.out.println("退出程序");
                break;
            }

            System.out.println("开始回答...");

            chatAssistant.chat(memoryId, prompt)
                    .doOnNext(System.out::print)
                    .blockLast();
            System.out.println();
        }
        System.out.println(memoryStore.getAllCachedContent());
    }

    /**
     * 构建消息数量限制记忆缓存
     *
     * @param instance 实例
     * @return {@link ChatAssistant }
     */
    private static ChatAssistant buildMessageWindowMemory(LLMChatModel instance, ChatMemoryStore memoryStore) {
        ChatMemoryProvider memoryProvider = memoryId ->
                MessageWindowChatMemory.builder()
                        .id(memoryId)
                        .maxMessages(100)
                        .chatMemoryStore(memoryStore)
                        .build()
                ;

        return AiServices.builder(ChatAssistant.class)
                .streamingChatModel(instance.getStreamChatModel())
                .chatMemoryProvider(memoryProvider)
                .build();
    }

    /**
     * 按 token 数量限制记忆缓存
     *
     * @param instance 实例
     * @return {@link ChatAssistant }
     */
    private static ChatAssistant buildTokenWindowMemory(LLMChatModel instance, ChatMemoryStore memoryStore) {

        OpenAiTokenCountEstimator openAiTokenCountEstimator = new OpenAiTokenCountEstimator("gpt-4");

        ChatMemoryProvider memoryProvider = memoryId ->
                TokenWindowChatMemory.builder()
                        .id(memoryId)
                        .maxTokens(1000, openAiTokenCountEstimator)
                        .chatMemoryStore(memoryStore)
                        .build();

        return AiServices.builder(ChatAssistant.class)
                .streamingChatModel(instance.getStreamChatModel())
                .chatMemoryProvider(memoryProvider)
                .build();
    }



    private static void loadEnv() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }
}