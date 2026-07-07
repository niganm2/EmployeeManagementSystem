package com.yule.service;

import java.util.List;
import java.util.Map;

public interface AiRemoteChatService {
    String callDeepSeek(String message);
    String callDeepSeekWithHistory(String message, List<Map<String, String>> history);
}
