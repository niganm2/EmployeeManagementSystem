package com.yule.service;

import java.util.List;
import java.util.Map;

public interface AiService {
    String chat(String message);
    String chatWithHistory(String message, List<Map<String, String>> history);
}