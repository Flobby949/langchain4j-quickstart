package top.flobby;


import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.memory.chat.TokenWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiTokenCountEstimator;
import dev.langchain4j.service.AiServices;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception{
        loadEnv();

        // 定义系统提示词，明确要求不要使用Markdown格式
        String systemPrompt =
                "请使用纯文本格式回答，不要使用Markdown或任何其他格式化语法。";


        LLMChatModel instance = LLMChatModel.getInstance();
        // 不能放在while循环中创建，保证只有一个聊天对象才可以用对话记忆

        // 无记忆
        // ChatNoMemoryAssistant chatAssistant = buildNoMemory(instance);
        // 按消息窗口数量记忆
        ChatMemoryAssistant chatAssistant = buildMessageWindowMemory(instance);
        // 按 token 数量记忆
        // ChatMemoryAssistant chatAssistant = buildTokenWindowMemory(instance);
        while (true) {
            Scanner scanner = new Scanner(System.in);
            System.out.println("请输入你的id：");
            int memoryId = scanner.nextInt();
            System.out.println("请输入你的问题：");
            String prompt = scanner.next();
            if (prompt.isEmpty()) {
                System.out.println("输入为空，退出程序");
                break;
            }

            System.out.println("开始回答...");

            // 创建包含系统消息和用户消息的消息列表
            List<ChatMessage> messages = new ArrayList<>();
            messages.add(SystemMessage.from(systemPrompt));
            messages.add(UserMessage.from(prompt));

           chatAssistant.chat(memoryId, messages)
                   .doOnNext(System.out::print)
                   .blockLast();
            System.out.println();
        }
    }

    private static ChatNoMemoryAssistant buildNoMemory(LLMChatModel instance) {
        return AiServices.create(ChatNoMemoryAssistant.class, instance.getStreamChatModel());
    }

    /**
     * 构建消息数量限制记忆缓存
     *
     * @param instance 实例
     * @return {@link ChatMemoryAssistant }
     */
    private static ChatMemoryAssistant buildMessageWindowMemory(LLMChatModel instance) {
        return AiServices.builder(ChatMemoryAssistant.class)
                .streamingChatModel(instance.getStreamChatModel())
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(100))
                .build();
    }

    /**
     * 按 token 数量限制记忆缓存
     *
     * @param instance 实例
     * @return {@link ChatMemoryAssistant }
     */
    private static ChatMemoryAssistant buildTokenWindowMemory(LLMChatModel instance) {

        OpenAiTokenCountEstimator openAiTokenCountEstimator = new OpenAiTokenCountEstimator("gpt-4");

        return AiServices.builder(ChatMemoryAssistant.class)
                .streamingChatModel(instance.getStreamChatModel())
                .chatMemoryProvider(memoryId -> TokenWindowChatMemory.withMaxTokens(1000, openAiTokenCountEstimator))
                .build();
    }

    private static void loadEnv() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }
}