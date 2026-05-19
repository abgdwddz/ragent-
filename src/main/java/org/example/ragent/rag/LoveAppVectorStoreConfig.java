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
 * 恋爱应用向量数据库配置，初始化并存储向量数据库 Bean。
 */
@Configuration
public class LoveAppVectorStoreConfig {

    @Resource
    private LoveAppDocumentLoader loveAppDocumentLoader;

    @Resource
    private TokenTextSplitter tokenTextSplitter;

    @Bean
    VectorStore loveAppVectorStore(EmbeddingModel dashscopeEmbeddingModel) {
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel).build();
        // 加载文档
        List<Document> documentList = loveAppDocumentLoader.loadMarkdowns();
        // 文本分割文档
        List<Document> splitDocuments = tokenTextSplitter.split(documentList);
        simpleVectorStore.add(splitDocuments);
        return simpleVectorStore;
    }

    @Bean
    public static TokenTextSplitter tokenTextSplitter() {
        return new TokenTextSplitter(
            800,   // defaultChunkSize (token数)
            200,   // minChunkSizeChars (最小字符数)
            50,    // minChunkLengthToEmbed (嵌入最小长度)
            5000,  // maxNumChunks (最大分块数)
            true   // keepSeparator (是否保留分隔符)
        );
    }
}