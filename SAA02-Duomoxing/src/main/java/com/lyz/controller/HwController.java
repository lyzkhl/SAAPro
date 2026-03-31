package com.lyz.controller;


import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai2")
public class HwController {


    @Qualifier("deepseekcm")
    @Autowired
    private ChatModel deepseekChatModel;

    @Qualifier("qwencm")
    @Autowired
    private ChatModel qwenChatModel;

    @GetMapping("/hello/simple")
    public String doChat(@RequestParam(name="message"  , defaultValue="who am i?") String message){
        String result = deepseekChatModel.call(message);
        return result;

    }
    @GetMapping("/hello/flux")
    public Flux<String> doFlux(@RequestParam(name="message"  , defaultValue="who am i?") String message){
        Flux<String> result = qwenChatModel.stream(message);
        return result;
    }



}
