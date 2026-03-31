package com.lyz.controller;


import com.lyz.service.RagService;
import com.lyz.service.RagService2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/ai62")
public class RagController {

    @Autowired
    private RagService ragService;
    @Autowired
    private RagService2 ragService2;


    @GetMapping("/hello/wenjian1")
    public Map<String,String> rag(
            @RequestParam(name="message",defaultValue="who am i?") String message
    ){
        String answer = ragService.rag(message);
        return Map.of("message",message,"answer",answer);
    }
    @GetMapping("/hello/wenjian2")
    public Map<String,String> rag2(
            @RequestParam(name="message",defaultValue="who am i?") String message
    ){
        String answer = ragService2.rag(message);
        return Map.of("message",message,"answer",answer);
    }

}
