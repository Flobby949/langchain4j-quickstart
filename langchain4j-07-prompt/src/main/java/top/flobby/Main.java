package top.flobby;


import dev.langchain4j.service.AiServices;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        loadEnv();

        LLMChatModel instance = LLMChatModel.getInstance();
        LawAssistant assistant = AiServices.create(LawAssistant.class, instance.getStreamChatModel());
        while (true) {
            Scanner scanner = new Scanner(System.in);
            System.out.println("请输入你的问题：");
            String prompt = scanner.next();
            if (prompt.isEmpty()) {
                System.out.println("输入为空，退出程序");
                break;
            }
            System.out.println("开始回答...");
            LawPrompt lawPrompt = new LawPrompt();
            lawPrompt.setQuestion(prompt);
            lawPrompt.setLength(100);
            // assistant.answer(prompt, 100)
            assistant.answer(lawPrompt)
                    .doOnNext(System.out::print)
                    .blockLast();
            System.out.println();
        }
    }

    private static void loadEnv() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }
}