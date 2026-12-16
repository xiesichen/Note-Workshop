package com.noteworkshop.controller;

import com.noteworkshop.pojo.RagAnswer;
import com.noteworkshop.service.RagService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * RAG 演示接口
 *
 * 1) 先重建索引：http://localhost:8080/ai/rag/rebuild
 * 2) 再提问：      http://localhost:8080/ai/rag/ask?q=MyBatis分页插件怎么配
 */
@RestController
@RequestMapping("/ai/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @GetMapping("/rebuild")
    public String rebuild() {
        int chunks = ragService.rebuildIndex();
        return chunks == 0 ? "没有可入库的笔记" : "索引重建完成，共 " + chunks + " 个片段";
    }

    @GetMapping("/ask")
    public RagAnswer ask(@RequestParam String q) {
        return ragService.ask(q);
    }
}
