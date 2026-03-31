package com.lyz.config;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LLMConfig {


    @Bean(name = "dashscope1cm")
    public ChatClient chatClient1(ChatModel dashscopeChatModel){
        return ChatClient.builder(dashscopeChatModel).build();
    }
    @Bean(name = "dashscope2cm")
    public ChatClient chatClient2(ChatModel dashscopeChatModel){
        return ChatClient.builder(dashscopeChatModel).build();
    }
}
