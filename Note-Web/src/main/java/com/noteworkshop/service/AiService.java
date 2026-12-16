package com.noteworkshop.service;

import com.noteworkshop.pojo.NoteAnalysis;
import reactor.core.publisher.Flux;

public interface AiService {


    String ping(String msg);

    String coach(String msg);

    /** 实验3：结构化输出（笔记分析） */
    NoteAnalysis analyze(String title, String content);

    /** 实验4：流式输出 */
    Flux<String> stream(String msg);

    /** 实验5：用 PromptTemplate 实现参数化提示词 */
    String summarizeByTemplate(String title, String content, int maxWords);

    String chatWithMemory(String sessionId, String msg);

    /** 清空某个会话的记忆 */
    void clearMemory(String sessionId);
}
