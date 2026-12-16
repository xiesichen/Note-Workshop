package com.noteworkshop.service;

import com.noteworkshop.pojo.RagAnswer;

public interface RagService {

    /** 重建向量索引：把公开笔记切块、向量化后存进 VectorStore，返回片段数 */
    int rebuildIndex();

    /** RAG 问答：检索相关笔记片段 → 拼 Prompt → 模型回答 */
    RagAnswer ask(String question);
}
