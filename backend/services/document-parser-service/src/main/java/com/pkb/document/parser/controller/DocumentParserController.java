package com.pkb.document.parser.controller;

import com.pkb.document.parser.DocumentParserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文档解析控制器
 * 提供REST API供其他服务调用
 */
@Slf4j
@RestController
@RequestMapping("/api/document-parser")
public class DocumentParserController {

    @Autowired
    private DocumentParserService documentParserService;

    /**
     * 解析上传的文档文件
     * @param file 文档文件
     * @return 解析结果
     */
    @PostMapping("/parse")
    public DocumentParserService.DocumentParseResult parseDocument(@RequestParam("file") MultipartFile file) {
        log.info("收到文档解析请求: {}", file.getOriginalFilename());
        return documentParserService.extractRawContent(file);
    }

    /**
     * 从文本内容解析
     * @param content 文本内容
     * @param fileName 文件名
     * @return 解析结果
     */
    @PostMapping("/parse-text")
    public DocumentParserService.DocumentParseResult parseText(
            @RequestParam("content") String content,
            @RequestParam("fileName") String fileName) {
        log.info("收到文本解析请求: {}", fileName);
        return documentParserService.extractFromText(content, fileName);
    }

    /**
     * 检测文档类型
     * @param file 文档文件
     * @return 文档类型
     */
    @PostMapping("/detect-type")
    public String detectDocumentType(@RequestParam("file") MultipartFile file) {
        log.info("检测文档类型: {}", file.getOriginalFilename());
        return documentParserService.detectDocumentType(file);
    }

    /**
     * 健康检查
     * @return 服务状态
     */
    @GetMapping("/health")
    public String health() {
        return "Document Parser Service is running";
    }
}
