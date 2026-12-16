package com.noteworkshop.controller;


import com.noteworkshop.pojo.NoteAnalysis;
import com.noteworkshop.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class AiController {
    @Autowired
    private AiService aiService;

    /**
     * 实验1：http://localhost:8080/ai/ping?msg=你好
     */
    @RequestMapping("/ping")
    public String ping(@RequestParam String msg) {
        return aiService.ping(msg);
    }

    /**
     * 实验2：http://localhost:8080/ai/coach?msg=什么是IOC
     */
    @GetMapping("/coach")
    public String coach(@RequestParam String msg) {
        return aiService.coach(msg);
    }


    @GetMapping("/analyze")
    public NoteAnalysis analyze(@RequestParam String title, @RequestParam String content) {
        return aiService.analyze(title, content);
    }
    @GetMapping(value = "/stream", produces = "text/event-stream")
    public Flux<String> stream(@RequestParam String msg) {
        return aiService.stream(msg);
    }



    /** 实验5：http://localhost:8080/ai/summarize?title=MyBatis分页&content=今天学了分页插件&maxWords=40 */
    @GetMapping("/summarize")
    public String summarize(@RequestParam String title,
                            @RequestParam String content,
                            @RequestParam(defaultValue = "60") int maxWords) {
        return aiService.summarizeByTemplate(title, content, maxWords);
    }

    /** 实验7：http://localhost:8080/ai/chat?sessionId=u1&msg=我叫谢思辰 */
    @GetMapping("/chat")
    public String chat(@RequestParam String sessionId, @RequestParam String msg) {
        return aiService.chatWithMemory(sessionId, msg);
    }

    /** 清空记忆：http://localhost:8080/ai/chat/clear?sessionId=u1 （学习用 GET，真实项目用 POST/DELETE） */
    @GetMapping("/chat/clear")
    public String clear(@RequestParam String sessionId) {
        aiService.clearMemory(sessionId);
        return "已清空会话 " + sessionId;
    }

}

