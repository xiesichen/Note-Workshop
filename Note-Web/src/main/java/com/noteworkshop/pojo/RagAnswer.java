package com.noteworkshop.pojo;

import java.util.List;

/** RAG 问答返回：答案 + 引用到的笔记标题 */
public record RagAnswer(String answer, List<String> sources) {}
