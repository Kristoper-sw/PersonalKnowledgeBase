package com.pkb.knowledge.client;

import com.pkb.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 分布式Agent服务Feign客户端
 * 调用各个独立的Agent微服务
 */
public interface AIAgentClient {

    /**
     * 文档解析服务客户端
     */
    @FeignClient(name = "document-parser-service", url = "http://localhost:10001")
    interface DocumentParserClient {
        @PostMapping("/api/document-parser/parse")
        Result<Map<String, Object>> parseDocument(@RequestParam("file") MultipartFile file);
        
        @PostMapping("/api/document-parser/parse-text")
        Result<Map<String, Object>> parseText(@RequestBody Map<String, String> request);
    }

    /**
     * 文档分析服务客户端
     */
    @FeignClient(name = "document-analyzer-service", url = "http://localhost:10002")
    interface DocumentAnalyzerClient {
        @PostMapping("/api/document-analyzer/analyze")
        Result<Map<String, Object>> analyzeDocument(@RequestBody Map<String, Object> request);
        
        @PostMapping("/api/document-analyzer/classify")
        Result<Map<String, Object>> classifyContent(@RequestBody Map<String, String> request);
    }

    /**
     * 向量化服务客户端
     */
    @FeignClient(name = "embedding-agent-service", url = "http://localhost:10003")
    interface EmbeddingClient {
        @PostMapping("/api/embedding/generate")
        Result<Map<String, Object>> generateEmbedding(@RequestBody Map<String, String> request);
        
        @PostMapping("/api/embedding/batch-generate")
        Result<List<Map<String, Object>>> generateEmbeddings(@RequestBody Map<String, Object> request);
        
        @PostMapping("/api/embedding/similarity/cosine")
        Result<Map<String, Object>> calculateSimilarity(@RequestBody Map<String, Object> request);
        
        @PostMapping("/api/embedding/normalize")
        Result<List<Double>> normalizeVector(@RequestBody Map<String, Object> request);
    }

    /**
     * RAG问答服务客户端
     */
    @FeignClient(name = "rag-agent-service", url = "http://localhost:10004")
    interface RAGClient {
        @PostMapping("/api/rag/answer")
        Result<Map<String, Object>> ragAnswer(@RequestBody Map<String, Object> request);
        
        @PostMapping("/api/rag/continue")
        Result<Map<String, Object>> continueConversation(@RequestBody Map<String, Object> request);
    }
}
