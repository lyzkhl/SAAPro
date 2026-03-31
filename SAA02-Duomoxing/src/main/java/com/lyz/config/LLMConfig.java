package com.lyz.config;


import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LLMConfig {


    @Bean(name="deepseekcm")
    public ChatModel deepseekChatModel(){
        return DashScopeChatModel.builder()
                .dashScopeApi(
                        DashScopeApi.builder()
                                .apiKey("sk-b1fcda3198f0450db64a3f78883432f4")
                                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                                .build()
                )
                .defaultOptions(
                        DashScopeChatOptions.builder()
                                .withModel("deepseek-v3.2")
                                .build()
                )
                .build();
    }

    @Bean(name="qwencm")
    public ChatModel qwenChatModel(){
        return DashScopeChatModel.builder()
                .dashScopeApi(
                        DashScopeApi.builder()
                                .apiKey("sk-b1fcda3198f0450db64a3f78883432f4")
                                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                                .build()
                )
                .defaultOptions(
                        DashScopeChatOptions.builder()
                                .withModel("qwen3-max")
                                .build()
                )
                .build();
    }
}
