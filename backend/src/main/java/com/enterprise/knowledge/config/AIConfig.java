package com.enterprise.knowledge.config;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * AI 配置类 - 支持多种 AI 提供商（使用纯 WebClient 实现）
 */
@Slf4j
@Component
@Data
public class AIConfig {

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${ai.providers.chatglm.enabled:false}")
    private boolean chatglmEnabled;

    @Value("${ai.providers.chatglm.base-url:}")
    private String chatglmBaseUrl;

    @Value("${ai.providers.chatglm.api-key:}")
    private String chatglmApiKey;

    @Value("${ai.providers.chatglm.model:glm-4}")
    private String chatglmModel;

    @Value("${ai.providers.openai.enabled:false}")
    private boolean openaiEnabled;

    @Value("${ai.providers.openai.base-url:https://api.openai.com/v1}")
    private String openaiBaseUrl;

    @Value("${ai.providers.openai.api-key:}")
    private String openaiApiKey;

    @Value("${ai.providers.openai.model:gpt-3.5-turbo}")
    private String openaiModel;

    @Value("${ai.providers.deepseek.enabled:false}")
    private boolean deepseekEnabled;

    @Value("${ai.providers.deepseek.base-url:https://api.deepseek.com/v1}")
    private String deepseekBaseUrl;

    @Value("${ai.providers.deepseek.api-key:}")
    private String deepseekApiKey;

    @Value("${ai.providers.deepseek.model:deepseek-chat}")
    private String deepseekModel;

    @Value("${ai.providers.siliconflow.enabled:false}")
    private boolean siliconflowEnabled;

    @Value("${ai.providers.siliconflow.base-url:}")
    private String siliconflowBaseUrl;

    @Value("${ai.providers.siliconflow.api-key:}")
    private String siliconflowApiKey;

    @Value("${ai.providers.siliconflow.model:}")
    private String siliconflowModel;

    @Value("${ai.default-provider:openai}")
    private String defaultProvider;

    /**
     * 初始化日志
     */
    @jakarta.annotation.PostConstruct
    public void init() {
        log.info("========== AI 配置加载 ==========");
        log.info("默认 Provider: {}", defaultProvider);
        log.info("SiliconFlow - enabled: {}, base-url: {}, model: {}, api-key: {}", 
                siliconflowEnabled, siliconflowBaseUrl, siliconflowModel, 
                siliconflowApiKey != null && !siliconflowApiKey.isEmpty() ? "已设置" : "未设置");
        log.info("================================");
    }

    /**
     * 同步调用 AI（返回完整响应）
     */
    public String chat(String prompt, String provider) {
        if (provider == null) {
            provider = defaultProvider;
        }

        try {
            switch (provider.toLowerCase()) {
                case "siliconflow":
                    if (siliconflowEnabled && StrUtil.isNotEmpty(siliconflowApiKey)) {
                        return siliconFlow(prompt);
                    }
                    log.warn("SiliconFlow 未启用或未配置 API Key");
                    break;
                    
                case "chatglm":
                    if (chatglmEnabled && StrUtil.isNotEmpty(chatglmApiKey)) {
                        return chatGLM(prompt);
                    }
                    log.warn("ChatGLM 未启用或未配置 API Key");
                    break;
                    
                case "deepseek":
                    if (deepseekEnabled && StrUtil.isNotEmpty(deepseekApiKey)) {
                        return deepSeek(prompt);
                    }
                    log.warn("DeepSeek 未启用或未配置 API Key");
                    break;
                    
                case "openai":
                default:
                    if (openaiEnabled && StrUtil.isNotEmpty(openaiApiKey)) {
                        return openAI(prompt);
                    }
                    log.warn("OpenAI 未启用或未配置 API Key");
                    break;
            }
        } catch (Exception e) {
            log.error("AI 调用失败: {}", e.getMessage(), e);
            return "抱歉，AI 服务暂时不可用: " + e.getMessage();
        }

        return "请配置 AI 提供商";
    }

    /**
     * 流式调用 AI（返回 SSE 流）
     */
    public Flux<String> chatStream(String prompt, String provider) {
        if (provider == null) {
            provider = defaultProvider;
        }

        try {
            switch (provider.toLowerCase()) {
                case "siliconflow":
                    if (siliconflowEnabled && StrUtil.isNotEmpty(siliconflowApiKey)) {
                        return siliconFlowStream(prompt);
                    }
                    log.warn("SiliconFlow 未启用或未配置 API Key");
                    break;
                    
                case "chatglm":
                    if (chatglmEnabled && StrUtil.isNotEmpty(chatglmApiKey)) {
                        return chatGLMStream(prompt);
                    }
                    log.warn("ChatGLM 未启用或未配置 API Key");
                    break;
                    
                case "deepseek":
                    if (deepseekEnabled && StrUtil.isNotEmpty(deepseekApiKey)) {
                        return deepSeekStream(prompt);
                    }
                    log.warn("DeepSeek 未启用或未配置 API Key");
                    break;
                    
                case "openai":
                default:
                    if (openaiEnabled && StrUtil.isNotEmpty(openaiApiKey)) {
                        return openAIStream(prompt);
                    }
                    log.warn("OpenAI 未启用或未配置 API Key");
                    break;
            }
        } catch (Exception e) {
            log.error("AI 流式调用失败: {}", e.getMessage(), e);
            return Flux.just("抱歉，AI 服务暂时不可用: " + e.getMessage());
        }

        return Flux.just("请配置 AI 提供商");
    }

    /**
     * OpenAI API 调用
     */
    private String openAI(String prompt) throws Exception {
        String url = openaiBaseUrl + "/chat/completions";
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", openaiModel);
        
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        requestBody.put("messages", new Object[]{message});
        
        String response = WebClient.builder()
                .baseUrl(url)
                .defaultHeader("Authorization", "Bearer " + openaiApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build()
                .post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
        
        return parseAIResponse(response);
    }

    /**
     * OpenAI 流式 API 调用
     */
    private Flux<String> openAIStream(String prompt) {
        String url = openaiBaseUrl + "/chat/completions";
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", openaiModel);
        requestBody.put("stream", true);
        
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        requestBody.put("messages", new Object[]{message});
        
        return WebClient.builder()
                .baseUrl(url)
                .defaultHeader("Authorization", "Bearer " + openaiApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build()
                .post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .map(this::parseStreamResponse);
    }

    /**
     * ChatGLM API 调用
     */
    private String chatGLM(String prompt) throws Exception {
        String url = chatglmBaseUrl + "/chat/completions";
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", chatglmModel);
        
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        requestBody.put("messages", new Object[]{message});
        
        String response = WebClient.builder()
                .baseUrl(url)
                .defaultHeader("Authorization", "Bearer " + chatglmApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build()
                .post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
        
        return parseAIResponse(response);
    }

    /**
     * ChatGLM 流式 API 调用
     */
    private Flux<String> chatGLMStream(String prompt) {
        String url = chatglmBaseUrl + "/chat/completions";
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", chatglmModel);
        requestBody.put("stream", true);
        
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        requestBody.put("messages", new Object[]{message});
        
        return WebClient.builder()
                .baseUrl(url)
                .defaultHeader("Authorization", "Bearer " + chatglmApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build()
                .post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .map(this::parseStreamResponse);
    }

    /**
     * SiliconFlow API 调用
     */
    private String siliconFlow(String prompt) throws Exception {
        String url = siliconflowBaseUrl + "/chat/completions";
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", siliconflowModel);
        
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        requestBody.put("messages", new Object[]{message});
        
        String response = WebClient.builder()
                .baseUrl(url)
                .defaultHeader("Authorization", "Bearer " + siliconflowApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build()
                .post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
        
        return parseAIResponse(response);
    }

    /**
     * SiliconFlow 流式 API 调用
     */
    private Flux<String> siliconFlowStream(String prompt) {
        String url = siliconflowBaseUrl + "/chat/completions";
        log.info("SiliconFlow 请求 URL: {}", url);
        log.info("SiliconFlow 模型: {}", siliconflowModel);
        log.info("SiliconFlow API Key 长度: {}", siliconflowApiKey != null ? siliconflowApiKey.length() : 0);
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", siliconflowModel);
        requestBody.put("stream", true);
        
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        requestBody.put("messages", new Object[]{message});
        
        log.info("请求体: {}", requestBody);
        
        return WebClient.builder()
                .baseUrl(url)
                .defaultHeader("Authorization", "Bearer " + siliconflowApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build()
                .post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .doOnNext(line -> log.info("收到原始响应: {}", line))
                .map(this::parseStreamResponse)
                .filter(content -> content != null && !content.isEmpty() && !"[DONE]".equals(content));
    }

    /**
     * DeepSeek API 调用
     */
    private String deepSeek(String prompt) throws Exception {
        String url = deepseekBaseUrl + "/chat/completions";
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", deepseekModel);
        
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        requestBody.put("messages", new Object[]{message});
        
        String response = WebClient.builder()
                .baseUrl(url)
                .defaultHeader("Authorization", "Bearer " + deepseekApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build()
                .post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
        
        return parseAIResponse(response);
    }

    /**
     * DeepSeek 流式 API 调用
     */
    private Flux<String> deepSeekStream(String prompt) {
        String url = deepseekBaseUrl + "/chat/completions";
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", deepseekModel);
        requestBody.put("stream", true);
        
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        requestBody.put("messages", new Object[]{message});
        
        return WebClient.builder()
                .baseUrl(url)
                .defaultHeader("Authorization", "Bearer " + deepseekApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build()
                .post()
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .map(this::parseStreamResponse);
    }

    /**
     * 解析 AI 响应
     */
    private String parseAIResponse(String response) throws Exception {
        JsonNode root = objectMapper.readTree(response);
        return root.path("choices")
                .path(0)
                .path("message")
                .path("content")
                .asText();
    }

    /**
     * 解析流式响应 - 支持多种格式
     */
    private String parseStreamResponse(String line) {
        try {
            // 处理空行
            if (line == null || line.trim().isEmpty()) {
                return "";
            }
            
            // SSE 格式: data: {...}
            String json = line;
            if (line.startsWith("data: ")) {
                json = line.substring(6).trim();
            }
            
            if ("[DONE]".equals(json)) {
                return "[DONE]";
            }
            
            JsonNode root = objectMapper.readTree(json);
            
            // 标准 OpenAI 格式: choices[0].delta.content
            JsonNode contentNode = root.path("choices").path(0).path("delta").path("content");
            if (!contentNode.isMissingNode() && !contentNode.isNull()) {
                String content = contentNode.asText();
                log.debug("解析到内容: {}", content.substring(0, Math.min(50, content.length())));
                return content;
            }
            
            // 备选格式: choices[0].message.content (某些API的非流式响应)
            contentNode = root.path("choices").path(0).path("message").path("content");
            if (!contentNode.isMissingNode() && !contentNode.isNull()) {
                return contentNode.asText();
            }
            
            // 备选格式: text (某些API格式)
            contentNode = root.path("text");
            if (!contentNode.isMissingNode() && !contentNode.isNull()) {
                return contentNode.asText();
            }
            
            log.debug("未能解析响应内容: {}", json);
        } catch (Exception e) {
            log.debug("解析流式响应失败: {}", line, e);
        }
        return "";
    }

    /**
     * 获取可用的提供商列表
     */
    public java.util.List<String> getAvailableProviders() {
        java.util.List<String> providers = new java.util.ArrayList<>();
        
        if (siliconflowEnabled && StrUtil.isNotEmpty(siliconflowApiKey)) {
            providers.add("siliconflow");
        }
        if (openaiEnabled && StrUtil.isNotEmpty(openaiApiKey)) {
            providers.add("openai");
        }
        if (chatglmEnabled && StrUtil.isNotEmpty(chatglmApiKey)) {
            providers.add("chatglm");
        }
        if (deepseekEnabled && StrUtil.isNotEmpty(deepseekApiKey)) {
            providers.add("deepseek");
        }
        
        return providers;
    }
}
