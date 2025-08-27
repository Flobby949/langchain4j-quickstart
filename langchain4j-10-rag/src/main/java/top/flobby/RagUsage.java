package top.flobby;


import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import io.github.cdimascio.dotenv.Dotenv;

import java.io.FileInputStream;
import java.util.Scanner;

/**
 * @author flobby
 */
public class RagUsage {
    public static void main(String[] args) throws Exception{
        loadEnv();

        LLMChatModel instance = LLMChatModel.getInstance();
        EmbeddingStore<TextSegment> embeddingStore = InMemoryConfig.getEmbeddingStore();

        // 加载外部源数据
        FileInputStream fileInputStream = new FileInputStream("/Users/flobby/IdeaProjects/langchain4j-learning/tmp/enum-code.pdf");
        Document document = new ApacheTikaDocumentParser().parse(fileInputStream);
        EmbeddingStoreIngestor.ingest(document, embeddingStore);

        // 先加载数据，再构建ai助手
        RagAssistant ragAssistant = buildRagAssistant(instance, embeddingStore);

        while (true) {
            Scanner scanner = new Scanner(System.in);
            System.out.println("请输入你的问题：");
            String prompt = scanner.next();
            if ("quit".equals(prompt)) {
                System.out.println("退出程序");
                break;
            }

            System.out.println("开始回答...");

            ragAssistant.chat(prompt)
                    .doOnNext(System.out::print)
                    .blockLast();
            System.out.println();
        }

    }


    public static RagAssistant buildRagAssistant(LLMChatModel instance, EmbeddingStore<TextSegment> embeddingStore) {
        return AiServices.builder(RagAssistant.class)
                .streamingChatModel(instance.getStreamingChatModel())
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .contentRetriever(EmbeddingStoreContentRetriever.from(embeddingStore))
                .build();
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