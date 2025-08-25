package top.flobby;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        loadEnv();


        LLMChatModel instance = LLMChatModel.getInstance();
        Scanner scanner = new Scanner(System.in);
        System.out.println("请输入你的问题：");
        String prompt = scanner.next();
        if (prompt.isEmpty()) {
            return;
        }
        String response = instance.getChatModel().chat(prompt);
        System.out.println(response);
    }

    private static void loadEnv() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }
}