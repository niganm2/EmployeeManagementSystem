package com.yule.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yule.exception.AiBizException;
import com.yule.exception.AiBizExceptionEnum;
import com.yule.service.AiRemoteChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

import static com.yule.constant.AiConstant.*;

@Service
@Slf4j
public class AiRemoteChatServiceImpl implements AiRemoteChatService {

    @Value("${ai.deepseek.api-key}")
    private String apiKey;

    @Value("${ai.deepseek.system-prompt:你是一个企业员工管理系统的AI助手。}")
    private String systemPrompt;

    @Resource
    private RestTemplate restTemplate;

    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";
    private static final String MODEL = "deepseek-chat";

    @Override
    public String callDeepSeek(String message) {
        String messagesJson = String.format(
            "[{\"role\":\"" + ROLE_SYSTEM + "\",\"content\":\"%s\"},{\"role\":\"" + ROLE_USER + "\",\"content\":\"%s\"}]",
            escapeJson(systemPrompt),
            escapeJson(message)
        );
        return doAiRequest(messagesJson);
    }

    @Override
    public String callDeepSeekWithHistory(String message, List<Map<String, String>> history) {
        StringBuilder messagesBuilder = new StringBuilder();
        messagesBuilder.append("[{\"role\":\"" + ROLE_SYSTEM + "\",\"content\":\"").append(escapeJson(systemPrompt)).append("\"}");

        if (history != null && !history.isEmpty()) {
            for (Map<String, String> item : history) {
                String role = item.get("role");
                String content = item.get("content");
                if (role != null && content != null) {
                    messagesBuilder.append(String.format(",{\"role\":\"%s\",\"content\":\"%s\"}", role, escapeJson(content)));
                }
            }
        }

        messagesBuilder.append(String.format(",{\"role\":\"" + ROLE_USER + "\",\"content\":\"%s\"}]", escapeJson(message)));
        return doAiRequest(messagesBuilder.toString());
    }

    private String doAiRequest(String messagesJson) {
        try {
            String jsonBody = String.format(
                "{\"model\":\"%s\",\"messages\":%s,\"temperature\":0.7}",
                MODEL,
                messagesJson
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<String> request = new HttpEntity<>(jsonBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(API_URL, request, String.class);

            return parseResponse(response.getBody());
        } catch (ResourceAccessException e) {
            log.error("AI接口调用超时", e);
            throw new AiBizException(AiBizExceptionEnum.AI_API_TIMEOUT, e);
        } catch (RestClientException e) {
            log.error("AI接口调用异常", e);
            throw new AiBizException(AiBizExceptionEnum.AI_API_ERROR, e);
        } catch (Exception e) {
            log.error("AI接口调用-未知异常", e);
            throw new AiBizException(AiBizExceptionEnum.AI_API_ERROR, e);
        }
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : str.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '/': sb.append("\\/"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    private String parseResponse(String response) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);
            JsonNode choices = root.get("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                JsonNode message = choices.get(0).get("message");
                if (message != null) {
                    JsonNode content = message.get("content");
                    if (content != null) {
                        return content.asText();
                    }
                }
            }
            log.warn("AI响应格式异常，无法解析内容：{}", response);
            throw new AiBizException(AiBizExceptionEnum.AI_PARSE_ERROR);
        } catch (AiBizException e) {
            throw e;
        } catch (Exception e) {
            log.error("AI响应解析异常", e);
            throw new AiBizException(AiBizExceptionEnum.AI_PARSE_ERROR, e);
        }
    }
}
