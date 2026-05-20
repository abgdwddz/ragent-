package org.example.ragent.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgDistanceType.COSINE_DISTANCE;
import static org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgIndexType.HNSW;

// 为方便开发调试和部署，临时注释，如果需要使用 PgVector 存储知识库，取消注释即可
@Configuration
public class PgVectorVectorStoreConfig {

    @Resource
    private LoveAppDocumentLoader loveAppDocumentLoader;

    @Bean
    public VectorStore pgVectorVectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel dashscopeEmbeddingModel) {
        // 确保 pgvector 扩展和表存在
        ensureSchema(jdbcTemplate);

        VectorStore vectorStore = PgVectorStore.builder(jdbcTemplate, dashscopeEmbeddingModel)
                .dimensions(1024)
                .distanceType(COSINE_DISTANCE)
                .indexType(HNSW)
                .initializeSchema(false)
                .schemaName("public")
                .vectorTableName("vector_store")
                .maxDocumentBatchSize(10)
                .build();
        // 加载文档（DashScope Embedding API 单批次限制10条，需手动分批）
        List<Document> documents = loveAppDocumentLoader.loadMarkdowns();
        int batchSize = 10;
        for (int i = 0; i < documents.size(); i += batchSize) {
            List<Document> batch = documents.subList(i, Math.min(i + batchSize, documents.size()));
            vectorStore.add(new ArrayList<>(batch));
        }
        return vectorStore;
    }

    private void ensureSchema(JdbcTemplate jdbcTemplate) {
        try {
            // 创建 pgvector 扩展（如果不存在）
            jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS vector");
            // 删除旧表（如果存在），确保 schema 干净
            jdbcTemplate.execute("DROP TABLE IF EXISTS public.vector_store");
            // 创建 vector_store 表
            jdbcTemplate.execute("""
                CREATE TABLE public.vector_store (
                    id uuid PRIMARY KEY,
                    content text,
                    metadata jsonb,
                    embedding vector(1024)
                )
                """);
            // 创建 HNSW 索引
            jdbcTemplate.execute("""
                CREATE INDEX ON public.vector_store
                USING hnsw (embedding vector_cosine_ops)
                WITH (m = 16, ef_construction = 64)
                """);
            System.out.println("PgVector schema initialized successfully.");
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize PgVector schema", e);
        }
    }
}

