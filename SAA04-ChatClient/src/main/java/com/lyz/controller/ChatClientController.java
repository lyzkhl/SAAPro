package com.lyz.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai4")
public class ChatClientController {

    @Autowired
    private ChatModel chatModel;

    @Qualifier("dashscope2cm")
    @Autowired
    private ChatClient chatClient;



    @GetMapping("/hello/chatmodel")
    public String chat1(@RequestParam(name="message"  , defaultValue="who am i?") String message){
        String result = chatModel.call(message);
        return result;

    }
    @GetMapping("/hello/chatclient")
    public String chat2(@RequestParam(name="message"  , defaultValue="who am i?") String message){
        String result = chatClient.prompt()
                .user(message)
                .call()
                .content();
        return result;
    }



}
