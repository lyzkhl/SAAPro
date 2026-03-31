package com.lyz.service;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class RagService {
    private final EmbeddingModel em;//嵌入模型，用于生成文本的向量
    private final ChatClient chatClient;// 聊天客户端，用于与 AI 进行交互3 usages
    private final List<String> docs = new ArrayList<>();//存储本地文档内容
    private final List<float[]> vectors = new ArrayList<>();//存储本地文档向量

    public RagService (EmbeddingModel embeddingModel, ChatClient.Builder chatBuilder) throws IOException {
        this.em = embeddingModel;
        this.chatClient = chatBuilder.build();
        // 加载本地文档
        ClassPathResource res = new ClassPathResource("古代诗歌中常用的意象.txt");
        String content = new String(res.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        //分割文档内容并生成向量
        for (String part : content.split("----")){
            System.out.println("part: " + part);
            if (part.isBlank()) continue;
            docs.add(part);//存储切分的文档内容
            vectors.add(em.embed(part));//将文档生成 embedding 并存储
        }

    }
    public String rag(String q) {
        // 1 生成用户问题的向量
        float[] qv = em.embed(q);
        // 最相似两个文档的索引
        int index1 = -1, index2 = -1;
        // 最相似两个文档的相似度
        double v1 = -1, v2 = -1;
        // 找到最相似的两个文档
        for (int i = 0; i < vectors.size(); i++) {
            // 计算用户问题向量与切分的每个文档向量的余弦相似度
            double sim = cosineSimilarity(qv, vectors.get(i));
            if (sim > v1) {
                index2 = index1;
                v2 = v1;
                index1 = i;
                v1 = sim;
            } else if (sim > v2) {
                index2 = i;
                v2 = sim;
            }
        }
        // 获取两个最相似文档的内容，拼接在一起作为上下文
        String ctx = docs.get(index1) + (index2 >= 0 ? "\n---\n" + docs.get(index2) : "");
        // 构建 AI 模型的提示信息，包含上下文和用户问题
        String prompt="以下是知识内容:\n"+ctx+"\n请基于上述知识回答用户问题:~"+q+"~";
        // 使用 ChatClient 流式构建
        var response  = chatClient
                .prompt(prompt)
                .system("你是知识助手，结合上下文回答问题")  // 添加用户提示词
                .user(q)  // 用户+上下文
                .call(); //发起同步调用
        // 获取内容文本
        return response.content();
    }
    // 余弦相似度对比
    private double cosineSimilarity(float[] a, float[] b){
        double dot = 0, na = 0, nb = 0;
        for (int i= 0; i< a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return dot/ (Math.sqrt(na)* Math.sqrt(nb));
    }
}
