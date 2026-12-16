package com.noteworkshop.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RAG 相关 Bean
 *
 * 向量模型：Ollama 本地模型 bge-m3（免费、不联网；对应 application.properties 里的 bge-m3）
 * 向量库：SimpleVectorStore（内存版，重启即清空，学习够用）
 */
@Configuration
public class RagConfig {

    @Bean
    public VectorStore vectorStore(@Qualifier("ollamaEmbeddingModel") EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}
