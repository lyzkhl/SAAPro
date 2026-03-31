package com.lyz.service;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
public class RagService2 {
    private final EmbeddingModel em;
    private final ChatClient chatClient;
    private final List<String> docs = new ArrayList<>();
    private final List<float[]> vectors = new ArrayList<>();
    public RagService2(EmbeddingModel embeddingModel, ChatClient. Builder chatBuilder) throws Exception {
        this.em = embeddingModel;
        this.chatClient = chatBuilder.build();// 创建 智普AI Chat 聊天客户端
        //1.从 resources 读取长文本文档
        var resource = new ClassPathResource("古代诗歌中常用的意象.txt");
        // 创建 TextReader 并读取文档内容
        TextReader reader = new TextReader(resource);
        List<Document> rawDocs = reader.read();
        //2.使用 TokenTextSplitter 工具将长文本拆分为合理大小片段
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(800)
                .withMinChunkSizeChars(400)
                .withKeepSeparator(true)
                .build();
        List<Document> chunks = splitter.apply(rawDocs);
        for (Document d : chunks) {
            // 获取文本内容，并去除首尾空白
            String text = d.getText().strip();
            System.out.println("text:" + text);
            if (text.isBlank()) continue;
            docs.add(text);//存储切分的文档内容
            vectors.add(em.embed(text));//将文档生成 embedding 并存储
        }

    }
    public String rag(String q) {
        //4.将用户提问 embedding
        float[]qVec = em.embed(q);
        //5.计算每个chunk 与提问的相似度，并找出前K 高
        int K= 5;
        double threshold=0.05;//相似度阅值
        // 该列表用于存储 大于阈值的 chunk 信息(chunk索引和相似度)
        List<IndexSim> sims = new ArrayList<>();
        for (int i = 0; i < vectors.size(); i++) {
            //  计算用户问题向量与切分的每个文档向量的余弦相似度
            double sim = cosinesimilarity(qVec, vectors.get(i));
            if (sim >= threshold) {
                sims.add(new IndexSim(i, sim));
            }
        }
        // 按相似度降序排序
        sims.sort((a, b) -> Double.compare(b.sim, a.sim));
        //取相似度最高的前K个片段
        List<IndexSim> topKs = sims.stream().limit(K).collect(Collectors.toList());
        //6.扩展上下文范围:在每个匹配片段基础上加入其前后相邻片段
        // / 为了避免重复，使用TreeSet 来存储所有需要的片段索引，TreeSet 会自动去重并排序，保持从小到大顺序
        Set<Integer> idxSet = new TreeSet<>();
        for (IndexSim is : topKs) {
            idxSet.add(is.index);
            if (is.index - 1 >= 0) idxSet.add(is.index - 1);
            if (is.index + 1 < docs.size()) idxSet.add(is.index + 1);
        }
        // 7.将这些片段拼接成最终上下文内容，用于生成回答
        String context = idxSet.stream()
                .map(docs::get)
                .collect(Collectors.joining("\n---\n"));
        String prompt="以下是相关知识片段:\n"+context+"\n请基于这些内容回答问题:~"+q+"~";
        //8.调用 ChatClient生成回答
        var response  = chatClient
                .prompt()
                .system("你是一个知识助手，请结合上下文进行回答")
                .user(prompt)
                .call();
        return response.content();
    }
    // 余弦相似度对比
    private double cosinesimilarity(float[] a, float[] b){
        double dot = 0, na = 0, nb = 0;
        for (int i= 0; i< a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return dot/ (Math.sqrt(na)* Math.sqrt(nb));
    }

    // TODO
    static class  IndexSim{
        public int index;
        public double sim;

        public IndexSim(int index, double sim) {
            this.index = index;
            this.sim = sim;
        }


    }
}
