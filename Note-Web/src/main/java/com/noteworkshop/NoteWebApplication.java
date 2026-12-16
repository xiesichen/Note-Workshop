package com.noteworkshop;

import org.springframework.ai.model.ollama.autoconfigure.OllamaChatAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


// exclude：只让 Ollama 提供向量模型(Embedding)，聊天仍用 DeepSeek(OpenAI 协议)
@SpringBootApplication(exclude = OllamaChatAutoConfiguration.class)
public class NoteWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(NoteWebApplication.class, args);
    }

}
