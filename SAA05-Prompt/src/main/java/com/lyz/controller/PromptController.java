package com.lyz.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai5")
public class PromptController {

    @Autowired
    private ChatClient chatClient;




    @GetMapping("/hello/chatmodel")
    public Flux<String> chat1(@RequestParam(name="message",defaultValue="who am i?") String message){
        Flux<String>  result= chatClient.prompt()
                .system("你是一个法律助手，只能回答法律问题，其他问题不可以回复")
                .user(message)
                .stream()
                .content();
        return result;
    }
}
