package top.flobby.cache;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.grpc.Collections;

import static java.util.UUID.randomUUID;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description :
 * @create : 2025-08-26 16:24
 **/

public class QdrantConfig {

    private static String host = "127.0.0.1";
    private static int grpcPort = 6334;
    private static String collectionName = "langchain4j-" + randomUUID();

    private static QdrantClient qdrantClient;
    private static EmbeddingStore<TextSegment> embeddingStore;

    // 私有构造函数，防止外部实例化
    private QdrantConfig() {}


    public static QdrantClient getQdrantClient() {
        if (qdrantClient == null) {
                    QdrantGrpcClient.Builder clientBuilder =
                            QdrantGrpcClient.newBuilder(host, grpcPort, false);
                    qdrantClient = new QdrantClient(clientBuilder.build());
        }
        qdrantClient.createCollectionAsync(collectionName,
                Collections.VectorParams.newBuilder().setDistance(Collections.Distance.Cosine)
                        .setSize(1024)
                        .build()
        );
        return qdrantClient;
    }

    public static EmbeddingStore<TextSegment> getEmbeddingStore() {
        if (embeddingStore == null) {
                    embeddingStore = QdrantEmbeddingStore.builder()
                            .host(host)
                            .port(grpcPort)
                            .collectionName(collectionName)
                            .build();
        }
        return embeddingStore;
    }
}
