package com.pkb.document.analyzer.controller;

import com.pkb.document.analyzer.DocumentAnalyzerService;
import com.pkb.document.analyzer.DocumentAnalyzerService.AnalysisStats;
import com.pkb.document.analyzer.DocumentAnalyzerService.DocumentAnalysisResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文档分析控制器
 * 提供REST API供其他服务调用
 */
@Slf4j
@RestController
@RequestMapping("/api/document-analyzer")
public class DocumentAnalyzerController {

    @Autowired
    private DocumentAnalyzerService documentAnalyzerService;

    /**
     * 分析文档内容
     * @param request 分析请求
     * @return 分析结果
     */
    @PostMapping("/analyze")
    public DocumentAnalysisResult analyzeDocument(@RequestBody AnalyzeRequest request) {
        log.info("收到文档分析请求: {}", request.getFileName());
        return documentAnalyzerService.analyzeDocument(request.getContent(), request.getFileName());
    }

    /**
     * 批量分析文档
     * @param request 批量分析请求
     * @return 分析结果列表
     */
    @PostMapping("/batch-analyze")
    public List<DocumentAnalysisResult> batchAnalyzeDocuments(@RequestBody BatchAnalyzeRequest request) {
        log.info("收到批量分析请求，数量: {}", request.getContents().size());
        return documentAnalyzerService.batchAnalyzeDocuments(request.getContents(), request.getFileNames());
    }

    /**
     * 获取分析统计信息
     * @return 统计信息
     */
    @GetMapping("/stats")
    public AnalysisStats getAnalysisStats() {
        return documentAnalyzerService.getAnalysisStats();
    }

    /**
     * 健康检查
     * @return 服务状态
     */
    @GetMapping("/health")
    public String health() {
        return "Document Analyzer Service is running";
    }

    /**
     * 分析请求
     */
    public static class AnalyzeRequest {
        private String content;
        private String fileName;

        // 构造函数
        public AnalyzeRequest() {}

        // Getters and Setters
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
    }

    /**
     * 批量分析请求
     */
    public static class BatchAnalyzeRequest {
        private List<String> contents;
        private List<String> fileNames;

        // 构造函数
        public BatchAnalyzeRequest() {}

        // Getters and Setters
        public List<String> getContents() { return contents; }
        public void setContents(List<String> contents) { this.contents = contents; }
        public List<String> getFileNames() { return fileNames; }
        public void setFileNames(List<String> fileNames) { this.fileNames = fileNames; }
    }
}
