package com.yule.controller;

import com.yule.pojo.Result;
import com.yule.service.AiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@RequestMapping("/ai")
@RestController
public class AiController {

    @Autowired
    private AiService aiService;

    @PostMapping("/chat")
    public Result chat(HttpServletRequest request) {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(request.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            String body = sb.toString();
            
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(body);
            String message = root.has("message") ? root.get("message").asText() : body;
            
            List<Map<String, String>> history = new ArrayList<>();
            if (root.has("history")) {
                history = mapper.convertValue(root.get("history"), new TypeReference<List<Map<String, String>>>() {});
            }
            
            log.info("AI对话请求：{}, 历史记录条数：{}", message, history.size());
            String response = aiService.chatWithHistory(message, history);
            return Result.success(response);
        } catch (Exception e) {
            log.error("AI对话异常", e);
            return Result.error("请求处理失败");
        }
    }
}