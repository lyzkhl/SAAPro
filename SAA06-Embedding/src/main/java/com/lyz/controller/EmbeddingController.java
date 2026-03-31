package com.lyz.controller;


import com.lyz.service.EmbeddingService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/ai61")
public class EmbeddingController {

    @Autowired
    private EmbeddingService embeddingService;


    @GetMapping("/hello")
    public Map<String,String> chatEmbedding(
            @RequestParam(name="message",defaultValue="who am i?") String message
    ){
        String result = embeddingService.chatEmbedding(message);
        return Map.of(message,result);
    }
}
