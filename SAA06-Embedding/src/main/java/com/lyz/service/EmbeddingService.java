package com.lyz.service;



import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {


    private EmbeddingModel embeddingModel;

    private List<String> docs =List.of(
            "我爱北京天安门",
            "今晚同学们都很热情",
            "那家餐馆的饭菜非常美味"
    );



    private List<float[]> vectors;

    public EmbeddingService(ZhiPuAiEmbeddingModel zhiPuAiEmbeddingModel){
        this.embeddingModel = zhiPuAiEmbeddingModel;
        // 对本地知识内容向量化
        this.vectors = this.embeddingModel.embed(docs);
    }

    public String chatEmbedding(String message) {
        // 1 向量化 message
        float[] embed = embeddingModel.embed(message);
        // 2 两个向量计算余弦相似度
        double maxSim = -1;
        int index=-1;
        for(int i=0;i<vectors.size();i++) {
            // -1,1
            double sim = cosineSimilarity(embed, vectors.get(i));
            if (sim > maxSim) {
                maxSim = sim;
                index = i;
            }
        }
        return docs.get(index);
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
