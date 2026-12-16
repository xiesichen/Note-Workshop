package com.noteworkshop.service.impl;

import com.noteworkshop.mapper.NoteMapper;
import com.noteworkshop.pojo.Note;
import com.noteworkshop.pojo.RagAnswer;
import com.noteworkshop.service.RagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class RagServiceImpl implements RagService {

    /** 每块最多多少字（太大检索不准，太小语义不完整） */
    private static final int CHUNK_SIZE = 400;

    /** 每次检索取几块 */
    private static final int TOP_K = 3;

    private final NoteMapper noteMapper;
    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    /** 已入库的 Document id，重建索引时先删掉旧的 */
    private final List<String> indexedIds = new ArrayList<>();

    public RagServiceImpl(NoteMapper noteMapper,
                          @Qualifier("chatClient") ChatClient chatClient,
                          VectorStore vectorStore) {
        this.noteMapper = noteMapper;
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
    }

    @Override
    public synchronized int rebuildIndex() {
        // 1. 清掉上一次的索引
        if (!indexedIds.isEmpty()) {
            vectorStore.delete(new ArrayList<>(indexedIds));
            indexedIds.clear();
        }

        // 2. 读公开笔记（NoteMapper.findAll 已过滤 deleted=0 且 is_public=1）
        List<Note> notes = noteMapper.findAll();
        List<Document> documents = new ArrayList<>();

        for (Note note : notes) {
            if (note.getContent() == null || note.getContent().isBlank()) {
                continue;
            }
            List<String> chunks = splitChunks(note.getContent(), CHUNK_SIZE);
            for (int i = 0; i < chunks.size(); i++) {
                String id = "note-" + note.getId() + "-" + i;
                Map<String, Object> metadata = new LinkedHashMap<>();
                metadata.put("noteId", note.getId());
                metadata.put("title", note.getTitle() == null ? "" : note.getTitle());
                metadata.put("chunkIndex", i);
                documents.add(new Document(id, chunks.get(i), metadata));
            }
        }

        if (documents.isEmpty()) {
            log.warn("没有可入库的笔记");
            return 0;
        }

        // 3. 向量化 + 入库（SimpleVectorStore 内部会调 EmbeddingModel）
        vectorStore.add(documents);
        documents.forEach(d -> indexedIds.add(d.getId()));

        log.info("索引重建完成：笔记 {} 条，片段 {} 个", notes.size(), documents.size());
        return documents.size();
    }

    @Override
    public RagAnswer ask(String question) {
        // 1. 检索最相关的几块
        List<Document> hits = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(TOP_K)
                        .build());

        if (hits == null || hits.isEmpty()) {
            return new RagAnswer("笔记库里没有找到相关内容。", List.of());
        }

        // 2. 拼材料 + 记录引用来源
        StringBuilder materials = new StringBuilder();
        List<String> sources = new ArrayList<>();
        int index = 1;
        for (Document doc : hits) {
            String title = String.valueOf(doc.getMetadata().getOrDefault("title", "未命名笔记"));
            materials.append("[").append(index++).append("] 《").append(title).append("》\n")
                    .append(doc.getText()).append("\n\n");
            if (!sources.contains(title)) {
                sources.add(title);
            }
        }

        // 3. 让模型只依据材料回答
        String answer = chatClient.prompt()
                .system("""
                        你是 Note-Workshop 的笔记助手。
                        规则：
                        1. 只能依据【材料】回答，不要使用材料以外的知识；
                        2. 材料里没有答案，就回答"笔记里没有找到相关内容"；
                        3. 回答时标注引用的编号，如 [1]；
                        4. 用中文，简洁。
                        """)
                .user("【材料】\n" + materials + "【问题】" + question)
                .call()
                .content();

        return new RagAnswer(answer, sources);
    }

    /**
     * 简单切块：先按换行分段，再把小段拼到不超过 maxLen 字符
     */
    private List<String> splitChunks(String content, int maxLen) {
        List<String> chunks = new ArrayList<>();
        StringBuilder buf = new StringBuilder();

        for (String line : content.split("\\R")) {
            String text = line.trim();
            if (text.isEmpty()) {
                continue;
            }
            // 单行就超长：硬切
            while (text.length() > maxLen) {
                chunks.add(text.substring(0, maxLen));
                text = text.substring(maxLen);
            }
            if (buf.length() + text.length() + 1 > maxLen) {
                if (buf.length() > 0) {
                    chunks.add(buf.toString());
                    buf.setLength(0);
                }
            }
            if (buf.length() > 0) {
                buf.append("\n");
            }
            buf.append(text);
        }
        if (buf.length() > 0) {
            chunks.add(buf.toString());
        }
        return chunks;
    }
}
