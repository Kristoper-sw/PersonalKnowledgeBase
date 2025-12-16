package com.pkb.rag.controller;

import com.pkb.rag.RAGAgentService;
import com.pkb.rag.RAGAgentService.RAGResult;
import com.pkb.rag.RAGAgentService.RAGStats;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * RAG问答控制器
 * 提供REST API供其他服务调用
 */
@Slf4j
@RestController
@RequestMapping("/api/rag")
public class RAGController {

    @Autowired
    private RAGAgentService ragAgentService;

    /**
     * RAG问答
     * @param request 问答请求
     * @return 问答结果
     */
    @PostMapping("/answer")
    public RAGResult answerQuestion(@RequestBody RAGRequest request) {
        log.info("收到RAG问答请求: {}", request.getQuestion());
        return ragAgentService.answerQuestion(request.getQuestion(), request.getContext());
    }

    /**
     * 继续对话
     * @param request 对话请求
     * @return 问答结果
     */
    @PostMapping("/continue")
    public RAGResult continueConversation(@RequestBody ConversationRequest request) {
        log.info("收到对话继续请求: {}", request.getQuestion());
        return ragAgentService.continueConversation(
                request.getQuestion(), 
                request.getContext(), 
                request.getHistory()
        );
    }

    /**
     * 批量问答
     * @param request 批量问答请求
     * @return 问答结果列表
     */
    @PostMapping("/batch-answer")
    public List<RAGResult> batchAnswerQuestions(@RequestBody BatchRAGRequest request) {
        log.info("收到批量问答请求，问题数量: {}", request.getQuestions().size());
        return ragAgentService.batchAnswerQuestions(request.getQuestions(), request.getContexts());
    }

    /**
     * 获取RAG统计信息
     * @return 统计信息
     */
    @GetMapping("/stats")
    public RAGStats getRAGStats() {
        return ragAgentService.getRAGStats();
    }

    /**
     * 健康检查
     * @return 服务状态
     */
    @GetMapping("/health")
    public String health() {
        return "RAG Agent Service is running";
    }

    /**
     * RAG问答请求
     */
    public static class RAGRequest {
        private String question;
        private String context;

        // 构造函数
        public RAGRequest() {}

        // Getters and Setters
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        public String getContext() { return context; }
        public void setContext(String context) { this.context = context; }
    }

    /**
     * 对话请求
     */
    public static class ConversationRequest {
        private String question;
        private String context;
        private List<String> history;

        // 构造函数
        public ConversationRequest() {}

        // Getters and Setters
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        public String getContext() { return context; }
        public void setContext(String context) { this.context = context; }
        public List<String> getHistory() { return history; }
        public void setHistory(List<String> history) { this.history = history; }
    }

    /**
     * 批量RAG请求
     */
    public static class BatchRAGRequest {
        private List<String> questions;
        private List<String> contexts;

        // 构造函数
        public BatchRAGRequest() {}

        // Getters and Setters
        public List<String> getQuestions() { return questions; }
        public void setQuestions(List<String> questions) { this.questions = questions; }
        public List<String> getContexts() { return contexts; }
        public void setContexts(List<String> contexts) { this.contexts = contexts; }
    }
}
