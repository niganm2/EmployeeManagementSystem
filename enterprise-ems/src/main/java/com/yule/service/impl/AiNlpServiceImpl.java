package com.yule.service.impl;

import com.yule.pojo.AiContext;
import com.yule.pojo.AiNlpProperties;
import com.yule.pojo.Dept;
import com.yule.pojo.Emp;
import com.yule.service.AiNlpService;
import com.yule.service.DeptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.yule.constant.AiConstant.*;

@Service
@Slf4j
public class AiNlpServiceImpl implements AiNlpService {

    @Resource
    private DeptService deptService;

    @Resource
    private AiNlpProperties aiNlpProperties;

    private List<String> addKeywords;
    private List<String> updateKeywords;
    private List<String> deleteKeywords;
    private List<String> queryKeywords;
    private List<String> invalidNameList;
    private List<String> queryMsgKeywords;
    private String nameSuffix;

    @PostConstruct
    public void init() {
        Map<String, List<String>> intentKeywords = aiNlpProperties.getIntentKeywords();
        if (intentKeywords != null) {
            addKeywords = intentKeywords.getOrDefault("add", Collections.emptyList());
            updateKeywords = intentKeywords.getOrDefault("update", Collections.emptyList());
            deleteKeywords = intentKeywords.getOrDefault("delete", Collections.emptyList());
            queryKeywords = intentKeywords.getOrDefault("query", Collections.emptyList());
        } else {
            addKeywords = Collections.emptyList();
            updateKeywords = Collections.emptyList();
            deleteKeywords = Collections.emptyList();
            queryKeywords = Collections.emptyList();
        }
        invalidNameList = aiNlpProperties.getInvalidNames() != null ? aiNlpProperties.getInvalidNames() : Collections.emptyList();
        queryMsgKeywords = aiNlpProperties.getQueryMessageKeywords() != null ? aiNlpProperties.getQueryMessageKeywords() : Collections.emptyList();
        nameSuffix = aiNlpProperties.getNameSuffix() != null ? aiNlpProperties.getNameSuffix() : "的";
        log.info("AI NLP配置加载完成：新增关键词{}个，修改关键词{}个，删除关键词{}个，查询关键词{}个，无效名称{}个",
                addKeywords.size(), updateKeywords.size(), deleteKeywords.size(), queryKeywords.size(), invalidNameList.size());
    }

    @Override
    public String detectAction(String message) {
        String lowerMsg = message.toLowerCase();

        for (String keyword : addKeywords) {
            if (lowerMsg.contains(keyword.toLowerCase())) {
                return ACTION_ADD;
            }
        }
        for (String keyword : updateKeywords) {
            if (lowerMsg.contains(keyword.toLowerCase())) {
                return ACTION_UPDATE;
            }
        }
        for (String keyword : deleteKeywords) {
            if (lowerMsg.contains(keyword.toLowerCase())) {
                return ACTION_DELETE;
            }
        }
        for (String keyword : queryKeywords) {
            if (lowerMsg.contains(keyword.toLowerCase())) {
                return ACTION_QUERY;
            }
        }
        return ACTION_CHAT;
    }

    @Override
    public String extractName(String message) {
        String result = null;

        if (result == null) {
            Pattern callPattern = Pattern.compile(KEYWORD_NAMED + "([\\u4e00-\\u9fa5]+?)" + INVALID_NAME_SUFFIX);
            Matcher callMatcher = callPattern.matcher(message);
            if (callMatcher.find()) {
                result = callMatcher.group(1);
            }
        }
        if (result == null) {
            Pattern callPattern = Pattern.compile(KEYWORD_NAMED + "([\\u4e00-\\u9fa5]{2,8})");
            Matcher callMatcher = callPattern.matcher(message);
            if (callMatcher.find()) {
                result = callMatcher.group(1);
            }
        }

        if (result == null) {
            Pattern empWithDe = Pattern.compile(KEYWORD_EMP_PREFIX + "([\\u4e00-\\u9fa5]{2,6}?)" + INVALID_NAME_SUFFIX);
            Matcher empWithDeMatcher = empWithDe.matcher(message);
            if (empWithDeMatcher.find()) {
                result = empWithDeMatcher.group(1);
            }
        }
        if (result == null) {
            Pattern empWithBoundary = Pattern.compile(KEYWORD_EMP_PREFIX + "([\\u4e00-\\u9fa5]{2,6}?)(?:" + KEYWORD_DELETE + "|" + KEYWORD_ADJUST + "|调动|" + KEYWORD_UPDATE + "|" + KEYWORD_QUERY + "|" + KEYWORD_ADD + "|" + KEYWORD_STATISTICS + "|" + KEYWORD_EXPORT + "|信息|档案|" + KEYWORD_ACCOUNT + "|" + KEYWORD_PERMISSION + "|" + KEYWORD_DEPT_PREFIX + "|" + KEYWORD_EMP_PREFIX + "|[人][员事]|\\s|，|。|！|？|$)");
            Matcher empWithBoundaryMatcher = empWithBoundary.matcher(message);
            if (empWithBoundaryMatcher.find()) {
                result = empWithBoundaryMatcher.group(1);
            }
        }
        if (result == null) {
            Pattern empNamePattern = Pattern.compile(KEYWORD_EMP_PREFIX + "([\\u4e00-\\u9fa5]{2,4})");
            Matcher empNameMatcher = empNamePattern.matcher(message);
            if (empNameMatcher.find()) {
                result = empNameMatcher.group(1);
            }
        }
        if (result == null) {
            Pattern deptWithDe = Pattern.compile(KEYWORD_DEPT_PREFIX + "([\\u4e00-\\u9fa5]{2,8}?)" + INVALID_NAME_SUFFIX);
            Matcher deptWithDeMatcher = deptWithDe.matcher(message);
            if (deptWithDeMatcher.find()) {
                result = deptWithDeMatcher.group(1);
            }
        }
        if (result == null) {
            Pattern deptWithBoundary = Pattern.compile(KEYWORD_DEPT_PREFIX + "([\\u4e00-\\u9fa5]{2,8}?)(?:" + KEYWORD_DELETE + "|" + KEYWORD_ADJUST + "|调动|" + KEYWORD_UPDATE + "|" + KEYWORD_QUERY + "|" + KEYWORD_ADD + "|" + KEYWORD_STATISTICS + "|" + KEYWORD_EXPORT + "|信息|" + KEYWORD_EMP_PREFIX + "|\\s|，|。|！|？|$)");
            Matcher deptWithBoundaryMatcher = deptWithBoundary.matcher(message);
            if (deptWithBoundaryMatcher.find()) {
                result = deptWithBoundaryMatcher.group(1);
            }
        }
        if (result == null) {
            Pattern deptNamePattern = Pattern.compile(KEYWORD_DEPT_PREFIX + "([\\u4e00-\\u9fa5]{2,8})");
            Matcher deptNameMatcher = deptNamePattern.matcher(message);
            if (deptNameMatcher.find()) {
                result = deptNameMatcher.group(1);
            }
        }

        if (result == null) {
            Pattern actionPattern = Pattern.compile("(" + KEYWORD_ADD + "|" + KEYWORD_NEW + "|" + KEYWORD_CREATE + "|" + KEYWORD_UPDATE + "|" + KEYWORD_DELETE + "|" + KEYWORD_QUERY + "|" + KEYWORD_VIEW + "|" + KEYWORD_SEARCH_ZH + "|搜索|" + KEYWORD_LIST + "|" + KEYWORD_EXPORT + "|" + KEYWORD_STATISTICS + "|" + KEYWORD_ADJUST + "|调动)(" + KEYWORD_EMP_PREFIX + "|" + KEYWORD_DEPT_PREFIX + "|" + KEYWORD_PERSONNEL + ")([\\u4e00-\\u9fa5]{2,6})");
            Matcher actionMatcher = actionPattern.matcher(message);
            if (actionMatcher.find()) {
                result = actionMatcher.group(3);
            }
        }

        if (result == null) {
            Pattern ofPattern = Pattern.compile("([\\u4e00-\\u9fa5]{2,8})" + INVALID_NAME_SUFFIX + "(" + KEYWORD_EMP_PREFIX + "|" + KEYWORD_DEPT_PREFIX + "|" + KEYWORD_PERSONNEL + ")");
            Matcher ofMatcher = ofPattern.matcher(message);
            if (ofMatcher.find()) {
                result = ofMatcher.group(1);
            }
        }

        if (result == null) {
            Pattern toPattern = Pattern.compile(KEYWORD_TO + "([\\u4e00-\\u9fa5]{2,8})");
            Matcher toMatcher = toPattern.matcher(message);
            if (toMatcher.find()) {
                String temp = toMatcher.group(1);
                if (!KEYWORD_EMPLOYEE.equals(temp) && !KEYWORD_DEPT.equals(temp)) {
                    result = temp;
                }
            }
        }
        if (result == null) {
            Pattern fromPattern = Pattern.compile(KEYWORD_FROM + "([\\u4e00-\\u9fa5]{2,8})");
            Matcher fromMatcher = fromPattern.matcher(message);
            if (fromMatcher.find()) {
                String temp = fromMatcher.group(1);
                if (!KEYWORD_EMPLOYEE.equals(temp) && !KEYWORD_DEPT.equals(temp)) {
                    result = temp;
                }
            }
        }

        if (result == null) {
            Pattern hasPattern = Pattern.compile(KEYWORD_HAS + "([\\u4e00-\\u9fa5]{2,8})");
            Matcher hasMatcher = hasPattern.matcher(message);
            if (hasMatcher.find()) {
                String temp = hasMatcher.group(1);
                if (!KEYWORD_EMPLOYEE.equals(temp) && !KEYWORD_DEPT.equals(temp)
                        && !temp.contains(KEYWORD_HOW_MANY) && !temp.contains("几")
                        && !temp.contains("位") && !temp.contains("个")
                        && !temp.contains("哪") && !temp.contains(KEYWORD_WHAT)
                        && !temp.contains("谁") && !temp.contains(KEYWORD_HOW_MANY_NUM)
                        && !temp.contains(KEYWORD_TOTAL) && !temp.contains(KEYWORD_COUNT_NUM)
                        && !isQuestionWord(temp) && !isInvalidName(temp)) {
                    result = temp;
                }
            }
        }

        if (result == null) {
            Pattern whichPattern = Pattern.compile("(" + KEYWORD_WHICH + "|" + KEYWORD_WHICH_ONE + "|" + KEYWORD_WHAT + "|" + KEYWORD_WHO + ")");
            Matcher whichMatcher = whichPattern.matcher(message);
            if (whichMatcher.find()) {
                return null;
            }
        }

        if (result != null && result.endsWith(INVALID_NAME_SUFFIX)) {
            result = result.substring(0, result.length() - 1);
        }

        if (result != null && isInvalidName(result)) {
            result = null;
        }

        return result;
    }

    @Override
    public String extractDeptName(String message) {
        Pattern toPattern = Pattern.compile(KEYWORD_TO + "([\\u4e00-\\u9fa5]{1,8})");
        Matcher toMatcher = toPattern.matcher(message);
        if (toMatcher.find()) {
            String temp = toMatcher.group(1);
            if (temp.contains("部") && !KEYWORD_DEPT.equals(temp)) {
                return temp;
            }
        }

        String dept = extractName(message);
        if(dept != null && dept.contains("部") && !KEYWORD_DEPT.equals(dept)){
            return dept;
        }
        return null;
    }

    @Override
    public boolean isInvalidName(String name) {
        if (name == null || name.isEmpty()) {
            return true;
        }
        for (String invalid : invalidNameList) {
            if (invalid.equals(name)) {
                return true;
            }
        }
        if (name.startsWith(KEYWORD_HOW_MANY) || name.startsWith("几")) {
            return true;
        }
        if (isQuestionWord(name)) {
            return true;
        }
        return false;
    }

    @Override
    public boolean isQuestionWord(String word) {
        if (word == null || word.isEmpty()) {
            return false;
        }
        for (String qw : QUESTION_WORDS) {
            if (word.equals(qw) || word.contains(qw)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Emp parseEmpFromMessage(String message) {
        Emp emp = new Emp();

        String name = extractName(message);
        if (name != null) {
            emp.setName(name);
        }

        if (message.contains(GENDER_MALE)) {
            emp.setGender(1);
        } else if (message.contains(GENDER_FEMALE)) {
            emp.setGender(2);
        }

        Pattern phonePattern = Pattern.compile("1[3-9]\\d{9}");
        Matcher phoneMatcher = phonePattern.matcher(message);
        if (phoneMatcher.find()) {
            emp.setPhone(phoneMatcher.group());
        }

        String deptName = extractDeptName(message);
        if (deptName != null) {
            Dept dept = getDeptByName(deptName);
            if (dept != null) {
                emp.setDeptId(dept.getId());
            }
        }

        emp.setUsername(name != null ? name.toLowerCase() : "user");
        emp.setPassword("123456");
        emp.setJob(1);
        emp.setSalary(5000);
        emp.setEntryDate(LocalDate.now());

        return emp;
    }

    private Dept getDeptByName(String deptName) {
        if (deptName == null || deptName.isEmpty()) {
            return null;
        }
        java.util.List<Dept> deptList = deptService.findAll();
        return deptList.stream()
            .filter(d -> d.getName().contains(deptName))
            .findFirst().orElse(null);
    }

    @Override
    public AiContext extractContextFromHistory(List<Map<String, String>> history) {
        AiContext context = new AiContext();
        if (history == null || history.isEmpty()) {
            return context;
        }

        for (int i = history.size() - 1; i >= 0; i--) {
            Map<String, String> item = history.get(i);
            if (!ROLE_USER.equals(item.get("role"))) {
                continue;
            }
            String message = item.get("content");
            if (message == null || message.isEmpty()) {
                continue;
            }

            if (!context.hasDept()) {
                String deptName = extractDeptName(message);
                if (deptName != null && !isInvalidName(deptName)) {
                    context.setDeptName(deptName);
                }
            }

            if (!context.hasEmp()) {
                String empName = extractEmpName(message);
                if (empName != null && !isInvalidName(empName)) {
                    context.setEmpName(empName);
                }
            }

            if (!context.hasStu()) {
                String stuName = extractStuName(message);
                if (stuName != null && !isInvalidName(stuName)) {
                    context.setStuName(stuName);
                }
            }

            if (!context.hasClazz()) {
                String clazzName = extractClazzName(message);
                if (clazzName != null && !isInvalidName(clazzName)) {
                    context.setClazzName(clazzName);
                }
            }

            if (context.hasEmp() && context.hasDept() && context.hasStu() && context.hasClazz()) {
                break;
            }
        }

        log.debug("从历史记录提取的上下文：{}", context);
        return context;
    }

    @Override
    public String injectContext(String message, AiContext context) {
        if (context == null || context.isEmpty()) {
            return message;
        }

        if (!isQueryMessage(message)) {
            return message;
        }

        // 检测当前消息的实体相关性，只注入相关上下文
        boolean msgHasStuOrClazz = message.contains(KEYWORD_STUDENT) || message.contains(KEYWORD_STU)
                || message.contains(KEYWORD_CLAZZ) || message.contains(KEYWORD_CLASS)
                || message.contains(KEYWORD_STU_EN) || message.contains(KEYWORD_CLAZZ_EN);
        boolean msgHasDept = message.contains(KEYWORD_DEPT) || message.contains(KEYWORD_DEPT_EN);
        boolean msgHasEmp = message.contains(KEYWORD_EMPLOYEE) || message.contains(KEYWORD_EMPLOYEE_EN)
                || message.contains(KEYWORD_PERSONNEL) || message.contains(KEYWORD_COLLEAGUE)
                || message.contains(KEYWORD_PERSON);

        StringBuilder injected = new StringBuilder();

        // 只在消息与学生/班级相关时，才注入班级上下文
        if (context.hasClazz() && !hasClazzInMessage(message) && msgHasStuOrClazz) {
            String name = context.getClazzName();
            injected.append(name);
            if (!name.endsWith(KEYWORD_CLASS)) {
                injected.append(KEYWORD_CLASS);
            }
        }

        // 只在消息与学生相关时，才注入学生上下文
        if (context.hasStu() && !hasStuInMessage(message) && msgHasStuOrClazz) {
            injected.append(KEYWORD_STU_PREFIX).append(context.getStuName());
        }

        // 只在消息与部门相关时，才注入部门上下文
        if (context.hasDept() && !hasDeptInMessage(message) && msgHasDept) {
            injected.append(context.getDeptName());
        }

        // 只在消息与员工相关时，才注入员工上下文
        if (context.hasEmp() && !hasEmpInMessage(message) && msgHasEmp) {
            injected.append(KEYWORD_EMP_PREFIX).append(context.getEmpName());
        }

        if (injected.length() > 0) {
            log.info("上下文注入：原消息='{}', 注入实体='{}', 新消息='{}'", message, injected, injected + message);
            return injected + message;
        }

        return message;
    }

    private String extractEmpName(String message) {
        String name = extractName(message);
        if (name == null || isInvalidName(name)) {
            return null;
        }
        if (name.contains("部")) {
            return null;
        }
        if (message.contains(KEYWORD_EMP_PREFIX) || message.contains(KEYWORD_EMPLOYEE) ||
                message.contains(KEYWORD_PERSONNEL) || message.contains(KEYWORD_COLLEAGUE)) {
            return name;
        }
        if (message.contains(KEYWORD_STU_PREFIX) || message.contains(KEYWORD_STUDENT) ||
                message.contains(KEYWORD_STU) || message.contains(KEYWORD_CLASS)) {
            return null;
        }
        return name;
    }

    @Override
    public String extractStuName(String message) {
        String result = null;

        Pattern stuWithDePattern = Pattern.compile(KEYWORD_STU_PREFIX + "([\\u4e00-\\u9fa5]{2,6}?)" + INVALID_NAME_SUFFIX);
        Matcher stuWithDeMatcher = stuWithDePattern.matcher(message);
        if (stuWithDeMatcher.find()) {
            result = stuWithDeMatcher.group(1);
        }

        if (result == null) {
            Pattern stuWithBoundary = Pattern.compile(KEYWORD_STU_PREFIX + "([\\u4e00-\\u9fa5]{2,6}?)(?:" + KEYWORD_DELETE + "|" + KEYWORD_QUERY + "|" + KEYWORD_ADD + "|" + KEYWORD_STATISTICS + "|" + KEYWORD_EXPORT + "|信息|档案|" + KEYWORD_CLAZZ_PREFIX + "|" + KEYWORD_CLASS + "|\\s|，|。|！|？|$)");
            Matcher stuWithBoundaryMatcher = stuWithBoundary.matcher(message);
            if (stuWithBoundaryMatcher.find()) {
                result = stuWithBoundaryMatcher.group(1);
            }
        }

        if (result == null) {
            Pattern stuNamePattern = Pattern.compile(KEYWORD_STU_PREFIX + "([\\u4e00-\\u9fa5]{2,4})");
            Matcher stuNameMatcher = stuNamePattern.matcher(message);
            if (stuNameMatcher.find()) {
                result = stuNameMatcher.group(1);
            }
        }

        if (result == null) {
            Pattern stuWithStuPattern = Pattern.compile(KEYWORD_STU + "([\\u4e00-\\u9fa5]{2,6})");
            Matcher stuWithStuMatcher = stuWithStuPattern.matcher(message);
            if (stuWithStuMatcher.find()) {
                result = stuWithStuMatcher.group(1);
            }
        }

        if (result != null && result.endsWith(INVALID_NAME_SUFFIX)) {
            result = result.substring(0, result.length() - 1);
        }

        if (result != null && isInvalidName(result)) {
            result = null;
        }

        return result;
    }

    @Override
    public String extractClazzName(String message) {
        String result = null;

        // 匹配 "XXX班" — 贪婪匹配（后续用stripActionPrefixes去除前导动作词）
        Pattern clazzPattern = Pattern.compile("([\\u4e00-\\u9fa5a-zA-Z0-9]{1,10})" + KEYWORD_CLASS);
        Matcher clazzMatcher = clazzPattern.matcher(message);
        if (clazzMatcher.find()) {
            result = clazzMatcher.group(1) + KEYWORD_CLASS;
        }

        // "班级XXX"
        if (result == null) {
            Pattern clazzPrefixPattern = Pattern.compile(KEYWORD_CLAZZ_PREFIX + "([\\u4e00-\\u9fa5a-zA-Z0-9]{1,10})");
            Matcher clazzPrefixMatcher = clazzPrefixPattern.matcher(message);
            if (clazzPrefixMatcher.find()) {
                result = clazzPrefixMatcher.group(1);
            }
        }

        // 清洗：去除前导动作词/关键字（"查询智能开发一班" → "智能开发一班"）
        if (result != null) {
            result = stripActionPrefixes(result);
        }

        if (result != null && isInvalidName(result)) {
            result = null;
        }

        return result;
    }

    /**
     * 去除名称前导的动作词（如"查询智能开发一班" → "智能开发一班"）
     */
    private String stripActionPrefixes(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        String[] prefixes = {
            KEYWORD_QUERY, KEYWORD_VIEW, KEYWORD_LOOK, KEYWORD_LIST, KEYWORD_SEARCH_ZH, "搜索",
            KEYWORD_ADD, KEYWORD_NEW, KEYWORD_CREATE, KEYWORD_INSERT,
            KEYWORD_UPDATE, KEYWORD_EDIT, KEYWORD_CHANGE, KEYWORD_ADJUST, KEYWORD_UPDATE_INFO,
            KEYWORD_DELETE, KEYWORD_REMOVE, KEYWORD_CANCEL,
            KEYWORD_EXPORT, KEYWORD_STATISTICS, KEYWORD_FIND, KEYWORD_SEARCH
        };
        for (String prefix : prefixes) {
            if (name.startsWith(prefix) && name.length() > prefix.length()) {
                String stripped = name.substring(prefix.length());
                if (stripped.length() >= 2) {
                    return stripped;
                }
            }
        }
        return name;
    }

    private boolean isQueryMessage(String message) {
        String lowerMsg = message.toLowerCase();
        for (String keyword : queryMsgKeywords) {
            if (lowerMsg.contains(keyword.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private boolean hasDeptInMessage(String message) {
        String deptName = extractDeptName(message);
        return deptName != null && !isInvalidName(deptName);
    }

    private boolean hasEmpInMessage(String message) {
        String empName = extractEmpName(message);
        return empName != null && !isInvalidName(empName);
    }

    private boolean hasStuInMessage(String message) {
        String stuName = extractStuName(message);
        return stuName != null && !isInvalidName(stuName);
    }

    private boolean hasClazzInMessage(String message) {
        String clazzName = extractClazzName(message);
        return clazzName != null && !isInvalidName(clazzName);
    }
}
