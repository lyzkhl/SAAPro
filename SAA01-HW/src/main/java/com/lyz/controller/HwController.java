package com.lyz.controller;


import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai1")
public class HwController {
    @Autowired
    private ChatModel chatModel;



    @GetMapping("/hello/simple")
    public String doChat(@RequestParam(name="message"  , defaultValue="who am i?") String message){
        String result = chatModel.call(message);
        return result;

    }
    @GetMapping("/hello/flux")
    public Flux<String> doFlux(@RequestParam(name="message"  , defaultValue="who am i?") String message){
        Flux<String> result = chatModel.stream(message);
        return result;
    }



}
