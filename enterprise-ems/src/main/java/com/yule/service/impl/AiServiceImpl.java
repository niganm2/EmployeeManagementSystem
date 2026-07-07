package com.yule.service.impl;

import com.yule.exception.AiBizException;
import com.yule.pojo.AiContext;
import com.yule.pojo.Dept;
import com.yule.pojo.Emp;
import com.yule.service.AiBizService;
import com.yule.service.AiNlpService;
import com.yule.service.AiRemoteChatService;
import com.yule.service.AiService;
import com.yule.service.DeptService;
import com.yule.service.EmpService;
import com.yule.utils.AiInputSanitizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

import static com.yule.constant.AiConstant.*;

@Service
@Slf4j
public class AiServiceImpl implements AiService {

    @Resource
    private AiNlpService aiNlpService;

    @Resource
    private AiBizService aiBizService;

    @Resource
    private AiRemoteChatService aiRemoteChatService;

    @Resource
    private EmpService empService;

    @Resource
    private DeptService deptService;

    @Override
    public String chat(String message) {
        return chatWithHistory(message, null);
    }

    @Override
    public String chatWithHistory(String message, List<Map<String, String>> history) {
        try {
            log.info("AI消息：{}, 历史记录条数：{}", message, history != null ? history.size() : 0);

            String cleanMessage = AiInputSanitizer.sanitize(message);
            if (!message.equals(cleanMessage)) {
                log.info("输入清洗：原消息=\"{}\"，清洗后=\"{}\"", message, cleanMessage);
            }
            if (cleanMessage == null || cleanMessage.isEmpty()) {
                return "请输入有效的内容。";
            }

            AiContext context = aiNlpService.extractContextFromHistory(history);
            String enhancedMessage = aiNlpService.injectContext(cleanMessage, context);

            if (!message.equals(enhancedMessage)) {
                log.info("上下文实体注入：");
                if (context.hasEmp()) {
                    log.info("  - 员工：{}", context.getEmpName());
                }
                if (context.hasDept()) {
                    log.info("  - 部门：{}", context.getDeptName());
                }
                if (context.hasStu()) {
                    log.info("  - 学生：{}", context.getStuName());
                }
                if (context.hasClazz()) {
                    log.info("  - 班级：{}", context.getClazzName());
                }
                log.info("增强后消息：{}", enhancedMessage);
            }

            if (history != null && !history.isEmpty()) {
                String lastAiResponse = "";
                for (int i = history.size() - 1; i >= 0; i--) {
                    Map<String, String> item = history.get(i);
                    if (ROLE_ASSISTANT.equals(item.get("role"))) {
                        lastAiResponse = item.get("content");
                        break;
                    }
                }
                log.debug("最后一条AI回复：{}", lastAiResponse);
                if (lastAiResponse.contains("部门名称")) {
                    String rawName = cleanMessage.trim();
                    if (!rawName.isEmpty() && !KEYWORD_DEPT.equals(rawName)) {
                        final String deptName = rawName.contains("部") ? rawName : rawName + "部";
                        boolean exists = aiBizService.getDeptByName(deptName) != null;
                        if (exists) {
                            return "部门 '" + deptName + "' 已存在！";
                        }
                        Dept dept = new Dept();
                        dept.setName(deptName);
                        deptService.add(dept);
                        return "成功添加部门：" + deptName;
                    }
                }
                if (lastAiResponse.contains("员工的姓名") || lastAiResponse.contains("员工姓名") || lastAiResponse.contains("哪位员工")) {
                    String empName = cleanMessage.trim();
                    if (!empName.isEmpty()) {
                            Emp existingEmp = aiBizService.getEmpByName(empName);
                            if (existingEmp != null) {
                            return "员工 '" + empName + "' 已存在！如需调整部门，请同时提供部门名称。";
                        }
                        Emp emp = new Emp();
                        emp.setName(empName);
                        empService.save(emp);
                        return "成功添加员工：" + empName;
                    }
                }
            }

            String action = aiNlpService.detectAction(enhancedMessage);

            if (ACTION_QUERY.equals(action)) {
                String result = aiBizService.handleQuery(enhancedMessage);
                if (result != null) {
                    return result;
                }
                return "抱歉，无法理解您的查询意图，请换一种方式描述，或提供更具体的信息。";
            } else if (ACTION_ADD.equals(action)) {
                String result = aiBizService.handleAdd(enhancedMessage);
                if (result != null) {
                    return result;
                }
                return "抱歉，无法理解您的添加请求，请提供更详细的信息（如姓名、部门名称等）。";
            } else if (ACTION_UPDATE.equals(action)) {
                String result = aiBizService.handleUpdate(enhancedMessage);
                if (result != null) {
                    return result;
                }
                return "抱歉，无法理解您的修改请求，请提供员工姓名和目标部门等信息。";
            } else if (ACTION_DELETE.equals(action)) {
                return aiBizService.handleDelete(enhancedMessage);
            } else {
                return aiRemoteChatService.callDeepSeekWithHistory(enhancedMessage, history);
            }
        } catch (AiBizException e) {
            log.error("AI业务异常：code={}, message={}", e.getCode(), e.getMessage());
            return e.getMessage();
        } catch (Exception e) {
            log.error("AI处理异常", e);
            return "抱歉，系统繁忙，请稍后再试。";
        }
    }
}
