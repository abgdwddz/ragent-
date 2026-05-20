package org.example.ragent.rag;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.Resource;

/**
 * 恋爱大师向量数据库配置（初始化基于内存的向量数据库 Bean）
 */
@Configuration
public class LoveAppVectorStoreConfig {

    @Resource
    private LoveAppDocumentLoader loveAppDocumentLoader;

    @Resource
    private TokenTextSplitter tokenTextSplitter;

    @Resource
    private MyKeywordEnricher myKeywordEnricher;

    @Bean
    VectorStore loveAppVectorStore(EmbeddingModel dashscopeEmbeddingModel) {
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel).build();
        List<Document> documentList = loveAppDocumentLoader.loadMarkdowns();
        //List<Document> splitDocuments = tokenTextSplitter.split(documentList);
        List<Document> enrichDocuments= myKeywordEnricher.enrichDocuments(documentList);
        //simpleVectorStore.add(splitDocuments);
        simpleVectorStore.add(enrichDocuments);
        return simpleVectorStore;
    }

    @Bean
    public static TokenTextSplitter tokenTextSplitter() {
        return new TokenTextSplitter(
            800,   // defaultChunkSize
            200,   // minChunkSizeChars
            50,    // minChunkLengthToEmbed
            5000,  // maxNumChunks
            true   // keepSeparator
        );
    }
}