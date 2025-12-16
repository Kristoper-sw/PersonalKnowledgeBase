package com.pkb.embedding.controller;

import com.pkb.embedding.EmbeddingAgentService;
import com.pkb.embedding.EmbeddingAgentService.EmbeddingResult;
import com.pkb.embedding.EmbeddingAgentService.EmbeddingStats;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 向量化控制器
 * 提供REST API供其他服务调用
 */
@Slf4j
@RestController
@RequestMapping("/api/embedding")
public class EmbeddingController {

    @Autowired
    private EmbeddingAgentService embeddingAgentService;

    /**
     * 向量化单个文本
     * @param request 向量化请求
     * @return 向量化结果
     */
    @PostMapping("/generate")
    public EmbeddingResult generateEmbedding(@RequestBody EmbeddingRequest request) {
        log.info("收到向量化请求: {}", request.getText().length());
        return embeddingAgentService.generateEmbedding(request.getText());
    }

    /**
     * 批量向量化文本
     * @param request 批量向量化请求
     * @return 向量化结果列表
     */
    @PostMapping("/batch-generate")
    public List<EmbeddingResult> generateEmbeddings(@RequestBody BatchEmbeddingRequest request) {
        log.info("收到批量向量化请求，数量: {}", request.getTexts().size());
        return embeddingAgentService.generateEmbeddings(request.getTexts());
    }

    /**
     * 计算余弦相似度
     * @param request 相似度计算请求
     * @return 相似度
     */
    @PostMapping("/similarity/cosine")
    public double calculateCosineSimilarity(@RequestBody SimilarityRequest request) {
        log.info("计算余弦相似度");
        return embeddingAgentService.calculateCosineSimilarity(request.getVector1(), request.getVector2());
    }

    /**
     * 计算欧几里得距离
     * @param request 距离计算请求
     * @return 距离
     */
    @PostMapping("/distance/euclidean")
    public double calculateEuclideanDistance(@RequestBody SimilarityRequest request) {
        log.info("计算欧几里得距离");
        return embeddingAgentService.calculateEuclideanDistance(request.getVector1(), request.getVector2());
    }

    /**
     * 计算曼哈顿距离
     * @param request 距离计算请求
     * @return 距离
     */
    @PostMapping("/distance/manhattan")
    public double calculateManhattanDistance(@RequestBody SimilarityRequest request) {
        log.info("计算曼哈顿距离");
        return embeddingAgentService.calculateManhattanDistance(request.getVector1(), request.getVector2());
    }

    /**
     * 向量归一化
     * @param request 归一化请求
     * @return 归一化后的向量
     */
    @PostMapping("/normalize")
    public List<Double> normalizeVector(@RequestBody NormalizeRequest request) {
        log.info("向量归一化");
        return embeddingAgentService.normalizeVector(request.getVector());
    }

    /**
     * 获取向量化统计信息
     * @return 统计信息
     */
    @GetMapping("/stats")
    public EmbeddingStats getEmbeddingStats() {
        return embeddingAgentService.getEmbeddingStats();
    }

    /**
     * 健康检查
     * @return 服务状态
     */
    @GetMapping("/health")
    public String health() {
        return "Embedding Agent Service is running";
    }

    /**
     * 向量化请求
     */
    public static class EmbeddingRequest {
        private String text;

        // 构造函数
        public EmbeddingRequest() {}

        // Getters and Setters
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
    }

    /**
     * 批量向量化请求
     */
    public static class BatchEmbeddingRequest {
        private List<String> texts;

        // 构造函数
        public BatchEmbeddingRequest() {}

        // Getters and Setters
        public List<String> getTexts() { return texts; }
        public void setTexts(List<String> texts) { this.texts = texts; }
    }

    /**
     * 相似度计算请求
     */
    public static class SimilarityRequest {
        private List<Double> vector1;
        private List<Double> vector2;

        // 构造函数
        public SimilarityRequest() {}

        // Getters and Setters
        public List<Double> getVector1() { return vector1; }
        public void setVector1(List<Double> vector1) { this.vector1 = vector1; }
        public List<Double> getVector2() { return vector2; }
        public void setVector2(List<Double> vector2) { this.vector2 = vector2; }
    }

    /**
     * 归一化请求
     */
    public static class NormalizeRequest {
        private List<Double> vector;

        // 构造函数
        public NormalizeRequest() {}

        // Getters and Setters
        public List<Double> getVector() { return vector; }
        public void setVector(List<Double> vector) { this.vector = vector; }
    }
}
