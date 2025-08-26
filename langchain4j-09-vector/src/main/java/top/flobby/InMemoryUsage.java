package top.flobby;


import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import io.github.cdimascio.dotenv.Dotenv;
import top.flobby.cache.InMemoryConfig;

import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;

public class InMemoryUsage {
    public static void main(String[] args) {
        loadEnv();

        LLMChatModel instance = LLMChatModel.getInstance();

        EmbeddingStore<TextSegment> embeddingStore = InMemoryConfig.getEmbeddingStore();

        EmbeddingModel embeddingModel = instance.getEmbeddingModel();
        generateVectorData(embeddingModel, embeddingStore);

        Scanner scanner = new Scanner(System.in);
        System.out.println("请输入你的问题：");
        String prompt = scanner.next();
        if ("quit".equals(prompt)) {
            System.out.println("退出程序");
            return;
        }

        Embedding promptEmbed = embeddingModel.embed(prompt).content();
        EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                .queryEmbedding(promptEmbed)
                .maxResults(3)
                .build();
        List<String> searchResult = embeddingStore.search(searchRequest).matches().stream()
                .map(EmbeddingMatch::embedded)
                .map(TextSegment::text)
                .toList();

        System.out.println("相似匹配结果：" + searchResult);

        String promptText = """
                请你根据向量数据库中的相似答案回答用户的问题，并告知用户相似匹配度，如果没有符合条件的结果，告知用户‘在知识库中未查询到相关内容’，不要自由发挥
                
                【提问】
                {{question}}
                
                【知识库内容】
                {{content}}
                
                """;


        String finalPrompt = promptText.replace("{{question}}", prompt)
                .replace("{{content}}", String.join("\n", searchResult));
        System.out.println("开始回答...");

        CountDownLatch countDownLatch = new CountDownLatch(1);

        instance.getStreamingChatModel().chat(finalPrompt, new StreamingChatResponseHandler() {
            @Override
            public void onPartialResponse(String s) {
                System.out.print(s);
            }

            @Override
            public void onCompleteResponse(ChatResponse chatResponse) {
                System.out.println();
                System.out.println("回答结束");
                countDownLatch.countDown();
            }

            @Override
            public void onError(Throwable throwable) {
                throwable.printStackTrace();
            }
        });
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        System.out.println();
    }

    private static void generateVectorData(EmbeddingModel embeddingModel, EmbeddingStore<TextSegment> embeddingStore) {
        // 写两首关于黄鹤楼的诗
        String poem1 = """
                崔颢《黄鹤楼》
                昔人已乘黄鹤去，此地空余黄鹤楼。 黄鹤一去不复返，白云千载空悠悠。 晴川历历汉阳树，芳草萋萋鹦鹉洲。 日暮乡关何处是？烟波江上使人愁。
                """;
        String poem2 = """
                李白《黄鹤楼送孟浩然之广陵》
                故人西辞黄鹤楼，烟花三月下扬州。 孤帆远影碧空尽，唯见长江天际流。
                """;
        String poem3 = """
                李白《望庐山瀑布》
                日照香炉生紫烟， 遥看瀑布挂前川。 飞流直下三千尺， 疑是银河落九天。
                """;
        TextSegment textSegment1 = TextSegment.from(poem1);
        TextSegment textSegment2 = TextSegment.from(poem2);
        TextSegment textSegment3 = TextSegment.from(poem3);
        List<Embedding> content = embeddingModel.embedAll(List.of(textSegment1, textSegment2, textSegment3)).content();
        embeddingStore.addAll(content, List.of(textSegment1, textSegment2, textSegment3));
    }

    private static void loadEnv() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        dotenv.entries().forEach(entry -> {
            System.setProperty(entry.getKey(), entry.getValue());
        });
    }
}