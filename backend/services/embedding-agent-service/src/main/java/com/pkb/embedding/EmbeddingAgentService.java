package com.pkb.embedding;

import com.pkb.ai.client.AIClient;
import com.pkb.ai.factory.AIServiceFactory;
import com.pkb.ai.model.TextEmbeddingRequest;
import com.pkb.ai.model.TextEmbeddingResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 向量化服务 - 专门负责文本向量化
 * 分布式Agent实例，专门负责向量化处理
 */
@Slf4j
@Service
public class EmbeddingAgentService {

    @Autowired
    private AIServiceFactory aiServiceFactory;

    /**
     * 向量化单个文本
     * @param text 文本内容
     * @return 向量化结果
     */
    public EmbeddingResult generateEmbedding(String text) {
        log.info("开始向量化文本，长度: {}", text.length());
        
        try {
            // 直接调用AI客户端进行向量化
            AIClient aiClient = aiServiceFactory.getDefaultClient();
            
            TextEmbeddingRequest request = new TextEmbeddingRequest();
            request.setText(text);
            request.setModel("text-embedding-v1"); // 使用通义千问的向量化模型
            
            TextEmbeddingResponse response = aiClient.generateEmbedding(request);
            
            if (response.getError() == null && response.getEmbedding() != null) {
                EmbeddingResult result = new EmbeddingResult();
                result.setSuccess(true);
                result.setVector(response.getEmbedding());
                result.setDimension(response.getEmbedding().size());
                result.setErrorMessage(null);
                
                log.info("文本向量化成功，维度: {}", result.getDimension());
                return result;
            } else {
                log.error("文本向量化失败: {}", response.getError());
                return createErrorResult("文本向量化失败: " + response.getError());
            }
            
        } catch (Exception e) {
            log.error("文本向量化异常", e);
            return createErrorResult("文本向量化异常: " + e.getMessage());
        }
    }

    /**
     * 批量向量化文本
     * @param texts 文本列表
     * @return 向量化结果列表
     */
    public List<EmbeddingResult> generateEmbeddings(List<String> texts) {
        log.info("开始批量向量化，数量: {}", texts.size());
        
        List<EmbeddingResult> results = new java.util.ArrayList<>();
        
        for (String text : texts) {
            EmbeddingResult result = generateEmbedding(text);
            results.add(result);
        }
        
        long successCount = results.stream().mapToLong(r -> r.isSuccess() ? 1 : 0).sum();
        log.info("批量向量化完成，成功: {}, 失败: {}", successCount, texts.size() - successCount);
        
        return results;
    }

    /**
     * 计算余弦相似度
     * @param vector1 向量1
     * @param vector2 向量2
     * @return 相似度
     */
    public double calculateCosineSimilarity(List<Double> vector1, List<Double> vector2) {
        log.debug("计算余弦相似度，向量1长度: {}, 向量2长度: {}", vector1.size(), vector2.size());
        
        try {
            if (vector1.size() != vector2.size()) {
                log.error("向量维度不匹配: {} vs {}", vector1.size(), vector2.size());
                return 0.0;
            }
            
            double dotProduct = 0.0;
            double norm1 = 0.0;
            double norm2 = 0.0;
            
            for (int i = 0; i < vector1.size(); i++) {
                dotProduct += vector1.get(i) * vector2.get(i);
                norm1 += vector1.get(i) * vector1.get(i);
                norm2 += vector2.get(i) * vector2.get(i);
            }
            
            if (norm1 == 0.0 || norm2 == 0.0) {
                return 0.0;
            }
            
            return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
        } catch (Exception e) {
            log.error("计算余弦相似度异常", e);
            return 0.0;
        }
    }

    /**
     * 计算欧几里得距离
     * @param vector1 向量1
     * @param vector2 向量2
     * @return 距离
     */
    public double calculateEuclideanDistance(List<Double> vector1, List<Double> vector2) {
        log.debug("计算欧几里得距离，向量1长度: {}, 向量2长度: {}", vector1.size(), vector2.size());
        
        try {
            if (vector1.size() != vector2.size()) {
                throw new IllegalArgumentException("向量维度不匹配");
            }
            
            double sum = 0.0;
            for (int i = 0; i < vector1.size(); i++) {
                double diff = vector1.get(i) - vector2.get(i);
                sum += diff * diff;
            }
            return Math.sqrt(sum);
        } catch (Exception e) {
            log.error("计算欧几里得距离异常", e);
            return Double.MAX_VALUE;
        }
    }

    /**
     * 计算曼哈顿距离
     * @param vector1 向量1
     * @param vector2 向量2
     * @return 距离
     */
    public double calculateManhattanDistance(List<Double> vector1, List<Double> vector2) {
        log.debug("计算曼哈顿距离，向量1长度: {}, 向量2长度: {}", vector1.size(), vector2.size());
        
        try {
            if (vector1.size() != vector2.size()) {
                throw new IllegalArgumentException("向量维度不匹配");
            }
            
            double sum = 0.0;
            for (int i = 0; i < vector1.size(); i++) {
                sum += Math.abs(vector1.get(i) - vector2.get(i));
            }
            return sum;
        } catch (Exception e) {
            log.error("计算曼哈顿距离异常", e);
            return Double.MAX_VALUE;
        }
    }

    /**
     * 向量归一化
     * @param vector 原始向量
     * @return 归一化后的向量
     */
    public List<Double> normalizeVector(List<Double> vector) {
        log.debug("向量归一化，向量长度: {}", vector.size());
        
        try {
            // 计算向量的模长
            double magnitude = 0.0;
            for (Double value : vector) {
                magnitude += value * value;
            }
            magnitude = Math.sqrt(magnitude);
            
            if (magnitude == 0.0) {
                return vector; // 零向量直接返回
            }
            
            // 归一化
            List<Double> normalized = new java.util.ArrayList<>();
            for (Double value : vector) {
                normalized.add(value / magnitude);
            }
            return normalized;
        } catch (Exception e) {
            log.error("向量归一化异常", e);
            return vector; // 返回原始向量
        }
    }

    /**
     * 获取向量化统计信息
     * @return 统计信息
     */
    public EmbeddingStats getEmbeddingStats() {
        // 这里可以添加统计逻辑
        return EmbeddingStats.builder()
                .totalProcessed(0)
                .successCount(0)
                .failureCount(0)
                .averageProcessingTime(0.0)
                .build();
    }

    /**
     * 创建错误结果
     */
    private EmbeddingResult createErrorResult(String error) {
        EmbeddingResult result = new EmbeddingResult();
        result.setSuccess(false);
        result.setErrorMessage(error);
        return result;
    }

    /**
     * 向量化结果
     */
    public static class EmbeddingResult {
        private List<Double> vector;
        private int dimension;
        private boolean success;
        private String errorMessage;

        // 构造函数
        public EmbeddingResult() {}

        // Getters and Setters
        public List<Double> getVector() { return vector; }
        public void setVector(List<Double> vector) { this.vector = vector; }
        public int getDimension() { return dimension; }
        public void setDimension(int dimension) { this.dimension = dimension; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    }

    /**
     * 向量化统计信息
     */
    public static class EmbeddingStats {
        private long totalProcessed;
        private long successCount;
        private long failureCount;
        private double averageProcessingTime;

        // 构造函数
        public EmbeddingStats() {}

        // Builder模式
        public static EmbeddingStatsBuilder builder() {
            return new EmbeddingStatsBuilder();
        }

        public static class EmbeddingStatsBuilder {
            private long totalProcessed;
            private long successCount;
            private long failureCount;
            private double averageProcessingTime;

            public EmbeddingStatsBuilder totalProcessed(long totalProcessed) {
                this.totalProcessed = totalProcessed;
                return this;
            }

            public EmbeddingStatsBuilder successCount(long successCount) {
                this.successCount = successCount;
                return this;
            }

            public EmbeddingStatsBuilder failureCount(long failureCount) {
                this.failureCount = failureCount;
                return this;
            }

            public EmbeddingStatsBuilder averageProcessingTime(double averageProcessingTime) {
                this.averageProcessingTime = averageProcessingTime;
                return this;
            }

            public EmbeddingStats build() {
                EmbeddingStats stats = new EmbeddingStats();
                stats.totalProcessed = this.totalProcessed;
                stats.successCount = this.successCount;
                stats.failureCount = this.failureCount;
                stats.averageProcessingTime = this.averageProcessingTime;
                return stats;
            }
        }

        // Getters and Setters
        public long getTotalProcessed() { return totalProcessed; }
        public void setTotalProcessed(long totalProcessed) { this.totalProcessed = totalProcessed; }
        public long getSuccessCount() { return successCount; }
        public void setSuccessCount(long successCount) { this.successCount = successCount; }
        public long getFailureCount() { return failureCount; }
        public void setFailureCount(long failureCount) { this.failureCount = failureCount; }
        public double getAverageProcessingTime() { return averageProcessingTime; }
        public void setAverageProcessingTime(double averageProcessingTime) { this.averageProcessingTime = averageProcessingTime; }
    }
}
