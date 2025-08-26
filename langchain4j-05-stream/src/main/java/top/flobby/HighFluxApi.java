package top.flobby;


import dev.langchain4j.service.AiServices;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.Scanner;

public class HighFluxApi {
    public static void main(String[] args) {
        loadEnv();

        Scanner scanner = new Scanner(System.in);
        System.out.println("请输入你的问题：");
        String prompt = scanner.next();
        if (prompt.isEmpty()) {
            return;
        }

        LLMChatModel instance = LLMChatModel.getInstance();
        ChatAssistant chatAssistant = AiServices.create(ChatAssistant.class, instance.getChatModel());
        chatAssistant.chatFlux(prompt).toStream().forEach(System.out::print);
    }

    private static void loadEnv() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }
}