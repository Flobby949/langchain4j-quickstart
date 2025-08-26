package top.flobby.cache;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description : 本地向量化
 * @create : 2025-08-26 17:26
 **/

public class InMemoryConfig {

    private static EmbeddingStore<TextSegment> embeddingStore;



    public static EmbeddingStore<TextSegment> getEmbeddingStore() {
        if (embeddingStore == null) {
            embeddingStore = new InMemoryEmbeddingStore<>();
        }
        return embeddingStore;
    }

}
