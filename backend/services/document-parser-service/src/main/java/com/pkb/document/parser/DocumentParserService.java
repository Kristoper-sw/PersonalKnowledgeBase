package com.pkb.document.parser;

import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * 文档解析服务 - 纯技术提取，不调用AI
 * 分布式Agent实例，专门负责文档内容提取
 */
@Slf4j
@Service
public class DocumentParserService {

    private final Tika tika = new Tika();

    /**
     * 文档解析结果
     */
    public static class DocumentParseResult {
        private String rawContent;
        private String fileName;
        private String mimeType;
        private long fileSize;
        private boolean success;
        private String error;

        // 构造函数
        public DocumentParseResult() {}

        // Getters and Setters
        public String getRawContent() { return rawContent; }
        public void setRawContent(String rawContent) { this.rawContent = rawContent; }
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        public String getMimeType() { return mimeType; }
        public void setMimeType(String mimeType) { this.mimeType = mimeType; }
        public long getFileSize() { return fileSize; }
        public void setFileSize(long fileSize) { this.fileSize = fileSize; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }

    /**
     * 提取文档原始内容
     * @param file 上传的文件
     * @return 解析结果
     */
    public DocumentParseResult extractRawContent(MultipartFile file) {
        try {
            log.info("开始提取文档内容，文件名: {}, 大小: {} bytes", 
                    file.getOriginalFilename(), file.getSize());
            
            // 使用Apache Tika提取内容
            String rawContent = tika.parseToString(file.getInputStream());
            
            if (rawContent == null || rawContent.trim().isEmpty()) {
                log.warn("文档内容为空: {}", file.getOriginalFilename());
                return createErrorResult("无法提取文档内容，文档可能为空或格式不支持");
            }
            
            // 检测MIME类型
            String mimeType = tika.detect(file.getInputStream());
            
            DocumentParseResult result = new DocumentParseResult();
            result.setSuccess(true);
            result.setRawContent(rawContent.trim());
            result.setFileName(file.getOriginalFilename());
            result.setMimeType(mimeType);
            result.setFileSize(file.getSize());
            
            log.info("文档内容提取成功，内容长度: {}, MIME类型: {}", 
                    rawContent.length(), mimeType);
            
            return result;
            
        } catch (IOException e) {
            log.error("读取文件失败: {}", file.getOriginalFilename(), e);
            return createErrorResult("读取文件失败: " + e.getMessage());
        } catch (TikaException e) {
            log.error("解析文档失败: {}", file.getOriginalFilename(), e);
            return createErrorResult("解析文档失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("文档提取异常: {}", file.getOriginalFilename(), e);
            return createErrorResult("文档提取异常: " + e.getMessage());
        }
    }

    /**
     * 从文本内容提取（用于已解析的文本）
     * @param content 文本内容
     * @param fileName 文件名
     * @return 解析结果
     */
    public DocumentParseResult extractFromText(String content, String fileName) {
        try {
            log.info("从文本内容提取，文件名: {}, 内容长度: {}", fileName, content.length());
            
            if (content == null || content.trim().isEmpty()) {
                return createErrorResult("文本内容为空");
            }
            
            DocumentParseResult result = new DocumentParseResult();
            result.setSuccess(true);
            result.setRawContent(content.trim());
            result.setFileName(fileName);
            result.setMimeType("text/plain");
            result.setFileSize(content.getBytes().length);
            
            log.info("文本内容提取成功，内容长度: {}", content.length());
            
            return result;
            
        } catch (Exception e) {
            log.error("文本提取异常: {}", fileName, e);
            return createErrorResult("文本提取异常: " + e.getMessage());
        }
    }

    /**
     * 检测文档类型
     * @param file 文件
     * @return 文档类型
     */
    public String detectDocumentType(MultipartFile file) {
        try {
            return tika.detect(file.getInputStream());
        } catch (IOException e) {
            log.error("检测文档类型失败", e);
            return "application/octet-stream";
        }
    }

    /**
     * 获取文档元数据
     * @param file 文件
     * @return 元数据信息
     */
    public String extractMetadata(MultipartFile file) {
        try {
            return tika.parseToString(file.getInputStream());
        } catch (Exception e) {
            log.error("提取元数据失败", e);
            return null;
        }
    }

    /**
     * 创建错误结果
     */
    private DocumentParseResult createErrorResult(String error) {
        DocumentParseResult result = new DocumentParseResult();
        result.setSuccess(false);
        result.setError(error);
        return result;
    }
}
