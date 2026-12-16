package com.noteworkshop.service.impl;

import com.noteworkshop.pojo.NoteAnalysis;
import com.noteworkshop.service.AiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Map;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;

@Slf4j
@Service
public class AiServiceImpl implements AiService {


    @Override
    public String coach(String msg) {
       return chatClient.prompt().system("你是我的 Java 老师。回答必须：① 100 字以内 ② 只讲中文 ③ 举一个例子。")
               .user(msg)
               .call()
               .content();

    }
    @Override
    public String ping(String msg){
        return chatClient.prompt().user(msg).call().content();
    }



    @Override
    public NoteAnalysis analyze(String title, String content) {
        String prompt = """
                请阅读下面的笔记，按要求输出 json：
                - summary：30 字以内摘要
                - tags：3 个中文标签
                - category：一个词分类（Java/数据库/网络/其他）

                标题：%s
                正文：%s
                """.formatted(title, cut(content, 2000));   // ★ 截断，别传超长

        return chatClient.prompt()
                .user(prompt)
                .call()
                .entity(NoteAnalysis.class);                 // ★ 自动 JSON→record
    }
    @Override
    public Flux<String> stream (String msg){
        return chatClient.prompt().user(msg).stream().content();
    }

    @Override
    public String summarizeByTemplate(String title, String content, int maxWords) {
        PromptTemplate template= PromptTemplate.builder()
                .template("""
                        请用不超过 {maxWords} 字总结下面这篇笔记。
                        要求：只输出总结本身，不要加"总结："之类的前缀。

                        标题：{title}
                        正文：
                        {content}
                        """)
                .build();

        String prompt =template.render(Map.of(
                "maxWords", maxWords,
                "title", title,
                "content", cut(content, 2000)   // 复用你已有的截断方法
        ));


return  chatClient.prompt().system("你是一名中文写作助手，输出简洁准确。")
        .user(prompt)
        .call()
        .content();


    }

    private String cut(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max);
    }

    private final ChatClient chatClient;        // 无记忆
    private final ChatClient memoryChatClient;  // 有记忆
    private final ChatMemory chatMemory;

    // ★ 现在容器里有 2 个 ChatClient Bean → 必须用 @Qualifier 指名
    public AiServiceImpl(@Qualifier("chatClient") ChatClient chatClient,
                         @Qualifier("memoryChatClient") ChatClient memoryChatClient,
                         ChatMemory chatMemory) {
        this.chatClient = chatClient;
        this.memoryChatClient = memoryChatClient;
        this.chatMemory = chatMemory;
    }
    @Override
    public String chatWithMemory(String sessionId, String msg) {
        log.info("会话 {} 提问: {}", sessionId, msg);

        return memoryChatClient.prompt()
                .user(msg)
                // ★ 关键：告诉 Advisor "这次属于哪个会话"
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
                .call()
                .content();
    }

    @Override
    public void clearMemory(String sessionId) {
        chatMemory.clear(sessionId);
        log.info("已清空会话 {}", sessionId);
    }

}



