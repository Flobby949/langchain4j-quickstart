package top.flobby;


import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.output.TokenUsage;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.Scanner;

public class LowApi {
    public static void main(String[] args) {
        loadEnv();

        LLMChatModel instance = LLMChatModel.getInstance();
        Scanner scanner = new Scanner(System.in);
        System.out.println("请输入你的问题：");
        String prompt = scanner.next();
        if (prompt.isEmpty()) {
            return;
        }
        UserMessage userMessage = UserMessage.from(prompt);
        ChatResponse chatResponse = instance.getChatModel().chat(userMessage);
        AiMessage aiMessage = chatResponse.aiMessage();
        String result = aiMessage.text();
        System.out.println("调用大模型返回结果："+ result);
        TokenUsage tokenUsage = chatResponse.tokenUsage();
        System.out.println("本地调用消耗的token: " + tokenUsage);
    }


    private static void loadEnv() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }
}