package top.flobby;


import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.Scanner;
import java.util.concurrent.CountDownLatch;

public class LowFluxApi {
    public static void main(String[] args) throws Exception{
        loadEnv();

        LLMChatModel instance = LLMChatModel.getInstance();
        Scanner scanner = new Scanner(System.in);
        System.out.println("请输入你的问题：");
        String prompt = scanner.next();
        if (prompt.isEmpty()) {
            return;
        }
        CountDownLatch countDownLatch = new CountDownLatch(1);
        System.out.println("开始回答...");
        instance.getChatModel().chat(prompt, new StreamingChatResponseHandler() {
            @Override
            public void onPartialResponse(String s) {
                System.out.print(s);
            }

            @Override
            public void onCompleteResponse(ChatResponse chatResponse) {
                System.out.println();
                System.out.println("回答结束，使用Token:" + chatResponse.tokenUsage().totalTokenCount());
                countDownLatch.countDown();
            }

            @Override
            public void onError(Throwable throwable) {
                throwable.printStackTrace();
            }
        });
        countDownLatch.await();
    }


    private static void loadEnv() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }
}