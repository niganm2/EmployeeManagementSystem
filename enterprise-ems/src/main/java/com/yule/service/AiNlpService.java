package com.yule.service;

import com.yule.pojo.AiContext;
import com.yule.pojo.Emp;

import java.util.List;
import java.util.Map;

public interface AiNlpService {
    String detectAction(String message);
    String extractName(String message);
    String extractDeptName(String message);
    String extractClazzName(String message);
    String extractStuName(String message);
    boolean isInvalidName(String name);
    boolean isQuestionWord(String word);
    Emp parseEmpFromMessage(String message);
    AiContext extractContextFromHistory(List<Map<String, String>> history);
    String injectContext(String message, AiContext context);
}
