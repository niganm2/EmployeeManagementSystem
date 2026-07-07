package com.yule.service.impl;

import com.yule.exception.AiBizException;
import com.yule.exception.AiBizExceptionEnum;
import com.yule.pojo.AiProperties;
import com.yule.pojo.Clazz;
import com.yule.pojo.ClazzQueryParam;
import com.yule.pojo.Dept;
import com.yule.pojo.Emp;
import com.yule.pojo.EmpQueryParam;
import com.yule.pojo.Stu;
import com.yule.pojo.StuQueryParam;
import com.yule.service.AiBizService;
import com.yule.service.AiNlpService;
import com.yule.service.ClazzService;
import com.yule.service.DeptService;
import com.yule.service.EmpService;
import com.yule.service.StuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.yule.constant.AiConstant.*;

@Service
@Slf4j
public class AiBizServiceImpl implements AiBizService {

    @Resource
    private EmpService empService;

    @Resource
    private DeptService deptService;

    @Resource
    private StuService stuService;

    @Resource
    private ClazzService clazzService;

    @Resource
    private AiNlpService aiNlpService;

    @Resource
    private AiProperties aiProperties;

    @Override
    public String handleQuery(String message) {
        try {
            // ========== 学生/班级查询（优先判断，避免"人"等宽泛关键字劫持） ==========
            boolean hasStuKeyword = message.contains(KEYWORD_STUDENT) || message.contains(KEYWORD_STU) || message.contains(KEYWORD_STU_EN);
            boolean hasClazzKeyword = message.contains(KEYWORD_CLAZZ) || message.contains(KEYWORD_CLAZZ_EN) || message.contains(KEYWORD_CLASS);
            if (hasStuKeyword || hasClazzKeyword) {
                // ====== 第一步：尝试提取具体班级名（XXX班）— 精确匹配优先 ======
                String className = aiNlpService.extractClazzName(message);
                if (className == null) {
                    String fromName = aiNlpService.extractName(message);
                    if (fromName != null && !aiNlpService.isInvalidName(fromName) && message.contains(KEYWORD_CLASS)) {
                        className = fromName;
                    }
                }
                // 过滤：如果提取的班级名包含比较/疑问关键词，说明这是比较查询，不是具体班级名
                if (className != null) {
                    if (className.contains(KEYWORD_MORE_THAN) || className.contains(KEYWORD_LESS_THAN)
                            || className.contains(KEYWORD_MOST) || className.contains(KEYWORD_LEAST)
                            || className.contains(KEYWORD_WHICH) || className.contains(KEYWORD_WHICH_ONE)
                            || className.contains(KEYWORD_WHICH_CLASS) || className.contains(KEYWORD_WHAT)
                            || className.contains(KEYWORD_HOW_MANY) || className.contains(KEYWORD_STATISTICS)
                            || className.contains(KEYWORD_COUNT_NUM) || className.contains(KEYWORD_TOTAL)) {
                        className = null;
                    }
                }
                // 只有当className存在且合法时，才走具体班级查询
                if (className != null && !KEYWORD_CLAZZ.equals(className) && !KEYWORD_CLASS.equals(className) && !aiNlpService.isInvalidName(className)) {
                    Clazz targetClazz = getClazzByName(className);
                    if (targetClazz != null) {
                        // 询问人数/总数
                        if (message.contains(KEYWORD_HOW_MANY) || message.contains(KEYWORD_TOTAL) || message.contains(KEYWORD_COUNT_NUM) || message.contains(KEYWORD_STATISTICS)) {
                            long count = stuService.countByClazzId(targetClazz.getId());
                            return targetClazz.getName() + " 的学生总数为 " + count + " 人。";
                        }
                        // 询问"X班有哪些学生" → 列出该班学生名单
                        if (message.contains(KEYWORD_WHICH) || message.contains(KEYWORD_WHICH_ONE)
                                || message.contains(KEYWORD_LIST) || message.contains(KEYWORD_VIEW)) {
                            StuQueryParam stuParam = new StuQueryParam();
                            stuParam.setClazzId(targetClazz.getId());
                            stuParam.setPageSize(9999);
                            List<Stu> classStus = stuService.page(stuParam).getRows();
                            if (classStus.isEmpty()) {
                                return targetClazz.getName() + " 暂无学生。";
                            }
                            StringBuilder sb = new StringBuilder(targetClazz.getName() + " 的学生名单：\n");
                            for (Stu stu : classStus) {
                                sb.append("- ").append(stu.getName())
                                  .append("，性别：").append(stu.getGender() == 1 ? GENDER_MALE : GENDER_FEMALE)
                                  .append("，状态：").append(stu.getStatus() != null ? stu.getStatus() : "未知")
                                  .append("\n");
                            }
                            return sb.toString();
                        }
                        long stuCount = stuService.countByClazzId(targetClazz.getId());
                        return "班级 '" + targetClazz.getName() + "'：\n" +
                                "• 教室：" + (targetClazz.getRoom() != null ? targetClazz.getRoom() : "无") + "\n" +
                                "• 班主任：" + (targetClazz.getTeacher() != null ? targetClazz.getTeacher() : "未安排") + "\n" +
                                "• 学生数量：" + stuCount;
                    }
                    // className 提取到了但DB中找不到 → 直接报错，不fall through
                    return "未找到名为 '" + className + "' 的班级记录。";
                }

                // ====== 第二步：没有具体班级名 → 检查比较/聚合查询（仅限班级维度） ======
                boolean hasComparative = message.contains(KEYWORD_MORE_THAN) || message.contains(KEYWORD_MORE_THAN_ALT) || message.contains(KEYWORD_MORE_THAN_ALT2)
                        || message.contains(KEYWORD_LESS_THAN) || message.contains(KEYWORD_LESS_THAN_ALT) || message.contains(KEYWORD_LESS_THAN_ALT2);
                boolean hasAggregation = message.contains(KEYWORD_MOST) || message.contains(KEYWORD_LEAST);
                boolean hasWhich = message.contains(KEYWORD_WHICH) || message.contains(KEYWORD_WHICH_ONE) || message.contains(KEYWORD_WHICH_CLASS);
                boolean hasCountContext = message.contains(KEYWORD_COUNT_NUM) || message.contains(KEYWORD_TOTAL) || message.contains(KEYWORD_HOW_MANY);
                // 仅当消息同时包含班级相关关键词时，才触发班级维度的比较/聚合/哪些查询
                boolean isClazzComparative = hasClazzKeyword && (hasComparative || hasAggregation || (hasWhich && hasCountContext));

                if (isClazzComparative) {
                    ClazzQueryParam clazzParam = new ClazzQueryParam();
                    clazzParam.setPage(1);
                    clazzParam.setPageSize(9999);
                    List<Clazz> allClazzList = clazzService.page(clazzParam).getRows();
                    int threshold = extractNumber(message);

                    if (hasComparative) {
                        List<Clazz> filtered = new ArrayList<>();
                        for (Clazz clazz : allClazzList) {
                            long count = stuService.countByClazzId(clazz.getId());
                            if (count > threshold) {
                                filtered.add(clazz);
                            }
                        }
                        if (filtered.isEmpty()) {
                            return "没有学生人数超过 " + threshold + " 人的班级。";
                        }
                        StringBuilder sb = new StringBuilder("学生人数超过 " + threshold + " 人的班级：\n");
                        for (Clazz clazz : filtered) {
                            long count = stuService.countByClazzId(clazz.getId());
                            sb.append("- ").append(clazz.getName()).append("（").append(count).append("人）\n");
                        }
                        return sb.toString();
                    }

                    if (message.contains(KEYWORD_LESS_THAN) || message.contains(KEYWORD_LESS_THAN_ALT) || message.contains(KEYWORD_LESS_THAN_ALT2)) {
                        List<Clazz> filtered = new ArrayList<>();
                        for (Clazz clazz : allClazzList) {
                            long count = stuService.countByClazzId(clazz.getId());
                            if (count < threshold) {
                                filtered.add(clazz);
                            }
                        }
                        if (filtered.isEmpty()) {
                            return "没有学生人数少于 " + threshold + " 人的班级。";
                        }
                        StringBuilder sb = new StringBuilder("学生人数少于 " + threshold + " 人的班级：\n");
                        for (Clazz clazz : filtered) {
                            long count = stuService.countByClazzId(clazz.getId());
                            sb.append("- ").append(clazz.getName()).append("（").append(count).append("人）\n");
                        }
                        return sb.toString();
                    }

                    if (hasAggregation) {
                        if (message.contains(KEYWORD_MOST)) {
                            Clazz topClazz = null;
                            long maxCount = -1;
                            for (Clazz clazz : allClazzList) {
                                long count = stuService.countByClazzId(clazz.getId());
                                if (count > maxCount) { maxCount = count; topClazz = clazz; }
                            }
                            if (topClazz != null) {
                                return "学生人数最多的班级是 " + topClazz.getName() + "，共有 " + maxCount + " 名学生。";
                            }
                            return "暂无班级数据。";
                        }
                        if (message.contains(KEYWORD_LEAST)) {
                            Clazz topClazz = null;
                            long minCount = Long.MAX_VALUE;
                            for (Clazz clazz : allClazzList) {
                                long count = stuService.countByClazzId(clazz.getId());
                                if (count < minCount) { minCount = count; topClazz = clazz; }
                            }
                            if (topClazz != null) {
                                return "学生人数最少的班级是 " + topClazz.getName() + "，共有 " + minCount + " 名学生。";
                            }
                            return "暂无班级数据。";
                        }
                    }

                    if (hasWhich) {
                        if (threshold > 0) {
                            List<Clazz> filtered = new ArrayList<>();
                            for (Clazz clazz : allClazzList) {
                                long count = stuService.countByClazzId(clazz.getId());
                                if (count > threshold) { filtered.add(clazz); }
                            }
                            if (filtered.isEmpty()) {
                                return "没有学生人数超过 " + threshold + " 人的班级。";
                            }
                            StringBuilder sb = new StringBuilder("学生人数超过 " + threshold + " 人的班级：\n");
                            for (Clazz clazz : filtered) {
                                long count = stuService.countByClazzId(clazz.getId());
                                sb.append("- ").append(clazz.getName()).append("（").append(count).append("人）\n");
                            }
                            return sb.toString();
                        }
                        StringBuilder sb = new StringBuilder("所有班级及学生人数：\n");
                        for (Clazz clazz : allClazzList) {
                            long count = stuService.countByClazzId(clazz.getId());
                            sb.append("- ").append(clazz.getName()).append("：").append(count).append("人\n");
                        }
                        return sb.toString();
                    }
                }

                // ====== 第三步：学生姓名查询 ======
                String stuName = aiNlpService.extractStuName(message);
                if (stuName == null) {
                    stuName = aiNlpService.extractName(message);
                }
                if (stuName != null && !KEYWORD_STUDENT.equals(stuName) && !KEYWORD_STU.equals(stuName) && !aiNlpService.isInvalidName(stuName)) {
                    if (!message.contains(KEYWORD_CLASS) || hasStuKeyword) {
                        Stu targetStu = getStuByName(stuName);
                        if (targetStu != null) {
                            if (message.contains(KEYWORD_ENROLL_DATE) || message.contains(KEYWORD_ENROLL_DATE_ALT)) {
                                return "学生 '" + targetStu.getName() + "' 的入学日期是：" +
                                    (targetStu.getEnrollDate() != null ? targetStu.getEnrollDate().toString() : "未知");
                            }
                            if (message.contains(KEYWORD_CLAZZ) || message.contains(KEYWORD_CLAZZ_NAME) || message.contains(KEYWORD_CLASS)) {
                                return "学生 '" + targetStu.getName() + "' 所在班级是：" +
                                    (targetStu.getClazzName() != null ? targetStu.getClazzName() : "未分配");
                            }
                            return "找到学生 '" + targetStu.getName() + "'：\n" +
                                    "• 性别：" + (targetStu.getGender() == 1 ? GENDER_MALE : GENDER_FEMALE) + "\n" +
                                    "• 手机号：" + (targetStu.getPhone() != null ? targetStu.getPhone() : "无") + "\n" +
                                    "• 班级：" + (targetStu.getClazzName() != null ? targetStu.getClazzName() : "未分配") + "\n" +
                                    "• 状态：" + (targetStu.getStatus() != null ? targetStu.getStatus() : "未知");
                        }
                        return "未找到名为 '" + stuName + "' 的学生记录。";
                    }
                }

                // ====== 学生字段过滤查询（状态/入学时间/班级归属） ======
                boolean hasStuFilter = message.contains(KEYWORD_GRADUATED) || message.contains(KEYWORD_STUDYING)
                        || message.contains(KEYWORD_ENROLL_DATE) || message.contains(KEYWORD_ENROLL_DATE_ALT)
                        || message.contains(KEYWORD_AFTER) || message.contains(KEYWORD_BEFORE);

                if (hasStuFilter) {
                    StuQueryParam filterParam = new StuQueryParam();
                    filterParam.setPageSize(9999);
                    List<Stu> allStus = stuService.page(filterParam).getRows();
                    int threshold = extractNumber(message);

                    // 状态过滤：已经毕业的 / 在读的
                    if (message.contains(KEYWORD_GRADUATED)) {
                        List<Stu> filtered = new ArrayList<>();
                        for (Stu stu : allStus) {
                            if (stu.getStatus() != null && stu.getStatus().contains(KEYWORD_GRADUATED)) {
                                filtered.add(stu);
                            }
                        }
                        if (filtered.isEmpty()) {
                            return "没有已毕业的学生。";
                        }
                        StringBuilder sb = new StringBuilder("已毕业的学生：\n");
                        for (Stu stu : filtered) {
                            sb.append("- ").append(stu.getName())
                              .append("，班级：").append(stu.getClazzName() != null ? stu.getClazzName() : "未分配")
                              .append("，入学时间：").append(stu.getEnrollDate() != null ? stu.getEnrollDate().toString() : "未知")
                              .append("\n");
                        }
                        return sb.toString();
                    }
                    if (message.contains(KEYWORD_STUDYING)) {
                        List<Stu> filtered = new ArrayList<>();
                        for (Stu stu : allStus) {
                            if (stu.getStatus() != null && stu.getStatus().contains(KEYWORD_STUDYING)) {
                                filtered.add(stu);
                            }
                        }
                        if (filtered.isEmpty()) {
                            return "没有在读的学生。";
                        }
                        StringBuilder sb = new StringBuilder("在读的学生：\n");
                        for (Stu stu : filtered) {
                            sb.append("- ").append(stu.getName())
                              .append("，班级：").append(stu.getClazzName() != null ? stu.getClazzName() : "未分配")
                              .append("\n");
                        }
                        return sb.toString();
                    }

                    // 入学时间：X年之后入学 / X年之前入学
                    if ((message.contains(KEYWORD_ENROLL_DATE) || message.contains(KEYWORD_ENROLL_DATE_ALT) || message.contains(KEYWORD_AFTER) || message.contains(KEYWORD_BEFORE))
                            && threshold >= 2000 && threshold <= 2100) {
                        if (message.contains(KEYWORD_AFTER)) {
                            List<Stu> filtered = new ArrayList<>();
                            for (Stu stu : allStus) {
                                if (stu.getEnrollDate() != null && stu.getEnrollDate().getYear() > threshold) {
                                    filtered.add(stu);
                                }
                            }
                            if (filtered.isEmpty()) {
                                return "没有在 " + threshold + " 年之后入学的学生。";
                            }
                            StringBuilder sb = new StringBuilder(threshold + " 年之后入学的学生：\n");
                            for (Stu stu : filtered) {
                                sb.append("- ").append(stu.getName())
                                  .append("，入学时间：").append(stu.getEnrollDate())
                                  .append("，班级：").append(stu.getClazzName() != null ? stu.getClazzName() : "未分配")
                                  .append("，状态：").append(stu.getStatus() != null ? stu.getStatus() : "未知")
                                  .append("\n");
                            }
                            return sb.toString();
                        }
                        if (message.contains(KEYWORD_BEFORE)) {
                            List<Stu> filtered = new ArrayList<>();
                            for (Stu stu : allStus) {
                                if (stu.getEnrollDate() != null && stu.getEnrollDate().getYear() < threshold) {
                                    filtered.add(stu);
                                }
                            }
                            if (filtered.isEmpty()) {
                                return "没有在 " + threshold + " 年之前入学的学生。";
                            }
                            StringBuilder sb = new StringBuilder(threshold + " 年之前入学的学生：\n");
                            for (Stu stu : filtered) {
                                sb.append("- ").append(stu.getName())
                                  .append("，入学时间：").append(stu.getEnrollDate())
                                  .append("，班级：").append(stu.getClazzName() != null ? stu.getClazzName() : "未分配")
                                  .append("，状态：").append(stu.getStatus() != null ? stu.getStatus() : "未知")
                                  .append("\n");
                            }
                            return sb.toString();
                        }
                    }
                }

                // ====== 第四步：学生总数 ======
                if (message.contains(KEYWORD_TOTAL) || message.contains(KEYWORD_HOW_MANY) || message.contains("总人数")) {
                    StuQueryParam param = new StuQueryParam();
                    long count = stuService.count(param);
                    return "当前系统共有 " + count + " 名学生。";
                }

                // ====== 第五步：列出班级（含人数） ======
                if (hasClazzKeyword && !hasStuKeyword) {
                    ClazzQueryParam clazzParam = new ClazzQueryParam();
                    clazzParam.setPage(1);
                    clazzParam.setPageSize(9999);
                    List<Clazz> clazzList = clazzService.page(clazzParam).getRows();
                    if (message.contains(KEYWORD_COUNT_NUM) || message.contains(KEYWORD_STATISTICS) || message.contains(KEYWORD_HOW_MANY)) {
                        StringBuilder sb = new StringBuilder("所有班级及学生人数：\n");
                        for (Clazz clazz : clazzList) {
                            long count = stuService.countByClazzId(clazz.getId());
                            sb.append("- ").append(clazz.getName()).append("：").append(count).append("人\n");
                        }
                        return sb.toString();
                    }
                    StringBuilder sb = new StringBuilder("班级列表：\n");
                    for (Clazz clazz : clazzList) {
                        sb.append("- ").append(clazz.getName()).append("\n");
                    }
                    return sb.toString();
                }

                // ====== 第六步：列出所有学生 ======
                StuQueryParam listParam = new StuQueryParam();
                listParam.setPageSize(9999);
                List<Stu> stuList = stuService.page(listParam).getRows();
                StringBuilder sb = new StringBuilder("学生列表：\n");
                for (Stu stu : stuList) {
                    sb.append("- ").append(stu.getName())
                      .append("，班级：").append(stu.getClazzName() != null ? stu.getClazzName() : "未分配")
                      .append("，状态：").append(stu.getStatus() != null ? stu.getStatus() : "未知")
                      .append("\n");
                }
                return sb.toString();
            }

            // ========== 部门查询 ==========
            if (message.contains(KEYWORD_DEPT) || message.contains(KEYWORD_DEPT_EN)) {
                String deptName = aiNlpService.extractName(message);
                if (deptName != null && !KEYWORD_DEPT.equals(deptName) && !KEYWORD_DEPT_EN.equalsIgnoreCase(deptName)) {
                    Dept targetDept = getDeptByName(deptName);
                    if (targetDept != null) {
                        long empCount = empService.countByDeptId(targetDept.getId());
                        return "部门 '" + targetDept.getName() + "'：\n" +
                                "• 创建时间：" + targetDept.getCreateTime() + "\n" +
                                "• 更新时间：" + targetDept.getUpdateTime() + "\n" +
                                "• 员工数量：" + empCount;
                    }
                    return "未找到名为 '" + deptName + "' 的部门记录。";
                }
                // 部门比较：哪个部门人数最多/最少
                if (message.contains(KEYWORD_WHICH) || message.contains(KEYWORD_MOST) || message.contains(KEYWORD_LEAST)) {
                    List<Dept> deptList = deptService.findAll();
                    if (message.contains(KEYWORD_MOST)) {
                        Dept topDept = null; long maxCount = -1;
                        for (Dept dept : deptList) {
                            long c = empService.countByDeptId(dept.getId());
                            if (c > maxCount) { maxCount = c; topDept = dept; }
                        }
                        if (topDept != null) return "人数最多的部门是 " + topDept.getName() + "，共有 " + maxCount + " 名员工。";
                        return "暂无部门数据。";
                    }
                    if (message.contains(KEYWORD_LEAST)) {
                        Dept topDept = null; long minCount = Long.MAX_VALUE;
                        for (Dept dept : deptList) {
                            long c = empService.countByDeptId(dept.getId());
                            if (c < minCount) { minCount = c; topDept = dept; }
                        }
                        if (topDept != null) return "人数最少的部门是 " + topDept.getName() + "，共有 " + minCount + " 名员工。";
                        return "暂无部门数据。";
                    }
                }
                List<Dept> deptList = deptService.findAll();
                StringBuilder result = new StringBuilder("部门列表：\n");
                for (Dept dept : deptList) {
                    result.append("- ").append(dept.getName()).append("\n");
                }
                return result.toString();
            }

            // ========== 员工查询（放在最后，避免"人"等宽泛关键字劫持学生/班级查询） ==========
            boolean hasStrongEmpKeyword = message.contains(KEYWORD_EMPLOYEE) || message.contains(KEYWORD_EMPLOYEE_EN) || message.contains(KEYWORD_EMPLOYEE_SHORT)
                    || message.contains(KEYWORD_PERSONNEL) || message.contains(KEYWORD_COLLEAGUE);
            boolean hasWeakEmpKeyword = message.contains(KEYWORD_PERSON);
            // "人"只作为辅助信号：必须有员工强关键字，或同时出现部门关键字才进入员工分支
            boolean isEmpQuery = hasStrongEmpKeyword || (hasWeakEmpKeyword && !hasStuKeyword && !hasClazzKeyword);
            if (isEmpQuery) {
                if (message.contains(KEYWORD_DEPT) || message.contains(KEYWORD_DEPT_EN)) {
                    String deptName = aiNlpService.extractDeptName(message);
                    if (deptName == null) deptName = aiNlpService.extractName(message);
                    if (deptName != null && !aiNlpService.isInvalidName(deptName)) {
                        Dept targetDept = getDeptByName(deptName);
                        if (targetDept != null) {
                            // 如果含"哪些/列出/都有谁"→列出该部门员工名单
                            if (message.contains(KEYWORD_WHICH) || message.contains(KEYWORD_LIST) || message.contains("都有谁")) {
                                EmpQueryParam deptEmpParam = new EmpQueryParam();
                                deptEmpParam.setPageSize(9999);
                                List<Emp> deptEmps = empService.page(deptEmpParam).getRows();
                                deptEmps.removeIf(e -> e.getDeptId() == null || !e.getDeptId().equals(targetDept.getId()));
                                if (deptEmps.isEmpty()) return targetDept.getName() + " 暂无员工。";
                                StringBuilder sb = new StringBuilder(targetDept.getName() + " 的员工：\n");
                                for (Emp e : deptEmps) {
                                    sb.append("- ").append(e.getName()).append("，职位：").append(getJobName(e.getJob())).append("\n");
                                }
                                return sb.toString();
                            }
                            long count = empService.countByDeptId(targetDept.getId());
                            return targetDept.getName() + " 共有 " + count + " 名员工。";
                        }
                    }
                }
                String empName = aiNlpService.extractName(message);
                if (empName != null && !KEYWORD_EMPLOYEE.equals(empName) && !KEYWORD_EMPLOYEE_EN.equalsIgnoreCase(empName) && !aiNlpService.isInvalidName(empName)) {
                    if (message.contains(KEYWORD_HOW_MANY) || message.contains("数量") || message.contains(KEYWORD_STATISTICS)) {
                        EmpQueryParam nameParam = new EmpQueryParam();
                        nameParam.setName(empName);
                        long count = empService.count(nameParam);
                        return "系统中名为 '" + empName + "' 的员工共有 " + count + " 位。";
                    }
                    Emp targetEmp = getEmpByName(empName);
                    if (targetEmp != null) {
                        if (message.contains(KEYWORD_ENTRY_DATE) || message.contains(KEYWORD_ENTRY_DATE_ALT) || message.contains("entry")) {
                            return "员工 '" + targetEmp.getName() + "' 的入职时间是：" +
                                (targetEmp.getEntryDate() != null ? targetEmp.getEntryDate().toString() : "未知");
                        }
                        if (message.contains(KEYWORD_SALARY) || message.contains(KEYWORD_WAGE) || message.contains("salary")) {
                            return "员工 '" + targetEmp.getName() + "' 的薪资是：" + targetEmp.getSalary();
                        }
                        if (message.contains(KEYWORD_PHONE) || message.contains(KEYWORD_TELEPHONE) || message.contains("phone")) {
                            return "员工 '" + targetEmp.getName() + "' 的手机号是：" + targetEmp.getPhone();
                        }
                        if (message.contains(KEYWORD_JOB) || message.contains(KEYWORD_POSITION) || message.contains("job")) {
                            return "员工 '" + targetEmp.getName() + "' 的职位是：" + getJobName(targetEmp.getJob());
                        }
                        if (message.contains(KEYWORD_DEPT) || message.contains(KEYWORD_DEPT_EN)) {
                            return "员工 '" + targetEmp.getName() + "' 所在部门是：" + targetEmp.getDeptName();
                        }
                        return "找到员工 '" + targetEmp.getName() + "'：\n" +
                                "• 职位：" + getJobName(targetEmp.getJob()) + "\n" +
                                "• 部门：" + targetEmp.getDeptName() + "\n" +
                                "• 薪资：" + targetEmp.getSalary() + "\n" +
                                "• 手机号：" + targetEmp.getPhone() + "\n" +
                                "• 入职时间：" + (targetEmp.getEntryDate() != null ? targetEmp.getEntryDate().toString() : "未知");
                    }
                    return "未找到名为 '" + empName + "' 的员工记录。";
                }
                // ====== 综合员工字段过滤查询 ======
                // 检测各类过滤条件
                boolean hasGenderFilter = message.contains(GENDER_MALE) || message.contains(GENDER_FEMALE);
                boolean hasSalaryFilter = message.contains(KEYWORD_SALARY) || message.contains(KEYWORD_SALARY_FILTER) || message.contains(KEYWORD_WAGE) || message.contains(KEYWORD_WAGE_FILTER);
                boolean hasJobFilter = message.contains(KEYWORD_JOB) || message.contains(KEYWORD_POSITION);
                boolean hasDateFilter = message.contains(KEYWORD_ENTRY_DATE) || message.contains(KEYWORD_ENTRY_DATE_ALT) || message.contains(KEYWORD_AFTER) || message.contains(KEYWORD_BEFORE);
                boolean hasNameFilter = message.contains(KEYWORD_SURNAME) || message.contains(KEYWORD_NAME_CONTAINS);
                boolean hasPhoneFilter = message.contains(KEYWORD_PHONE) || message.contains(KEYWORD_TELEPHONE) || message.contains(KEYWORD_START_WITH) || message.contains(KEYWORD_END_WITH);
                boolean hasDeptFilterInEmp = message.contains(KEYWORD_DEPT) || message.contains(KEYWORD_DEPT_EN);
                boolean isCountQuery = message.contains(KEYWORD_HOW_MANY) || message.contains(KEYWORD_HOW_MUCH) || message.contains(KEYWORD_HOW_FEW) || message.contains(KEYWORD_HOW_MANY_NUM) || message.contains(KEYWORD_TOTAL) || message.contains(KEYWORD_COUNT) || message.contains("多少人") || message.contains("几位") || message.contains("多少个");
                boolean isListQuery = message.contains(KEYWORD_WHICH) || message.contains(KEYWORD_LIST) || message.contains(KEYWORD_VIEW) || message.contains("列出") || message.contains("都有谁");

                boolean hasAnyFilter = hasGenderFilter || hasSalaryFilter || hasJobFilter || hasDateFilter || hasNameFilter || hasPhoneFilter || isListQuery;

                if (hasAnyFilter) {
                    EmpQueryParam allParam = new EmpQueryParam();
                    allParam.setPageSize(9999);
                    List<Emp> allEmps = empService.page(allParam).getRows();
                    int[] nums = extractNumbers(message);
                    int threshold = nums.length > 0 ? nums[0] : 0;
                    int threshold2 = nums.length > 1 ? nums[1] : 0;

                    List<Emp> filtered = new ArrayList<>(allEmps);

                    // --- 性别过滤 ---
                    if (hasGenderFilter) {
                        int targetGender = message.contains(GENDER_MALE) ? 1 : 2;
                        filtered.removeIf(e -> e.getGender() == null || e.getGender() != targetGender);
                    }

                    // --- 薪资过滤 ---
                    if (hasSalaryFilter) {
                        if (message.contains(KEYWORD_MORE_THAN) || message.contains(KEYWORD_MORE_THAN_ALT2) || message.contains(KEYWORD_ABOVE)) {
                            filtered.removeIf(e -> e.getSalary() == null || e.getSalary() <= threshold);
                        } else if (message.contains(KEYWORD_LESS_THAN) || message.contains(KEYWORD_LESS_THAN_ALT) || message.contains(KEYWORD_LESS_THAN_ALT2) || message.contains(KEYWORD_BELOW)) {
                            filtered.removeIf(e -> e.getSalary() == null || e.getSalary() >= threshold);
                        } else if (message.contains(KEYWORD_BETWEEN) && threshold2 > threshold) {
                            filtered.removeIf(e -> e.getSalary() == null || e.getSalary() < threshold || e.getSalary() > threshold2);
                        } else if (message.contains(KEYWORD_HIGHEST)) {
                            Emp top = null; int max = -1;
                            for (Emp e : filtered) { if (e.getSalary() != null && e.getSalary() > max) { max = e.getSalary(); top = e; } }
                            filtered.clear(); if (top != null) filtered.add(top);
                        } else if (message.contains(KEYWORD_LOWEST)) {
                            Emp top = null; int min = Integer.MAX_VALUE;
                            for (Emp e : filtered) { if (e.getSalary() != null && e.getSalary() < min) { min = e.getSalary(); top = e; } }
                            filtered.clear(); if (top != null) filtered.add(top);
                        }
                    }

                    // --- 职位过滤 ---
                    if (hasJobFilter) {
                        String jobName = extractJobName(message);
                        if (jobName != null) {
                            Integer jobCode = getJobCodeByName(jobName);
                            if (jobCode != null) {
                                filtered.removeIf(e -> e.getJob() == null || !e.getJob().equals(jobCode));
                            }
                        }
                    }

                    // --- 入职日期过滤 ---
                    if (hasDateFilter && threshold >= 2000 && threshold <= 2100) {
                        if (message.contains(KEYWORD_AFTER)) {
                            filtered.removeIf(e -> e.getEntryDate() == null || e.getEntryDate().getYear() <= threshold);
                        } else if (message.contains(KEYWORD_BEFORE)) {
                            filtered.removeIf(e -> e.getEntryDate() == null || e.getEntryDate().getYear() >= threshold);
                        } else if (message.contains(KEYWORD_BETWEEN) && threshold2 > threshold) {
                            filtered.removeIf(e -> e.getEntryDate() == null || e.getEntryDate().getYear() < threshold || e.getEntryDate().getYear() > threshold2);
                        } else {
                            // "2023年入职" → 精确年份匹配
                            filtered.removeIf(e -> e.getEntryDate() == null || e.getEntryDate().getYear() != threshold);
                        }
                    }

                    // --- 姓名过滤 ---
                    if (hasNameFilter) {
                        if (message.contains(KEYWORD_SURNAME)) {
                            // "姓张的员工" → 提取姓氏
                            String surname = extractSurname(message);
                            if (surname != null) {
                                filtered.removeIf(e -> e.getName() == null || !e.getName().startsWith(surname));
                            }
                        } else if (message.contains(KEYWORD_NAME_CONTAINS)) {
                            String namePart = extractNameContains(message);
                            if (namePart != null) {
                                filtered.removeIf(e -> e.getName() == null || !e.getName().contains(namePart));
                            }
                        }
                    }

                    // --- 手机号过滤 ---
                    if (hasPhoneFilter) {
                        if (message.contains(KEYWORD_START_WITH)) {
                            String prefix = extractPhonePrefix(message);
                            if (prefix != null) {
                                filtered.removeIf(e -> e.getPhone() == null || !e.getPhone().startsWith(prefix));
                            }
                        } else if (message.contains(KEYWORD_END_WITH)) {
                            String suffix = extractPhonePrefix(message);
                            if (suffix != null) {
                                filtered.removeIf(e -> e.getPhone() == null || !e.getPhone().endsWith(suffix));
                            }
                        } else if (message.contains(KEYWORD_NOT_HAVE) || message.contains(KEYWORD_NONE)) {
                            filtered.removeIf(e -> e.getPhone() != null && !e.getPhone().isEmpty());
                        }
                    }

                    // --- 部门过滤（在员工查询内部） ---
                    if (hasDeptFilterInEmp) {
                        // "没有部门"/"未分配部门"→查找deptId为空的员工
                        if (message.contains(KEYWORD_NOT_HAVE) || message.contains(KEYWORD_NONE) || message.contains("未分配")) {
                            filtered.removeIf(e -> e.getDeptId() != null);
                        } else {
                            String deptName = aiNlpService.extractDeptName(message);
                            if (deptName == null) deptName = aiNlpService.extractName(message);
                            if (deptName != null && !KEYWORD_DEPT.equals(deptName) && !aiNlpService.isInvalidName(deptName)) {
                                Dept targetDept = getDeptByName(deptName);
                                if (targetDept != null) {
                                    filtered.removeIf(e -> e.getDeptId() == null || !e.getDeptId().equals(targetDept.getId()));
                                }
                            }
                        }
                    }

                    // --- 输出结果 ---
                    // 确定过滤标签
                    StringBuilder label = new StringBuilder();
                    if (hasGenderFilter) label.append(message.contains(GENDER_MALE) ? "男" : "女");
                    if (hasJobFilter) { String jn = extractJobName(message); if (jn != null) label.append(jn); }
                    if (hasDeptFilterInEmp) { String dn = aiNlpService.extractDeptName(message); if (dn == null) dn = aiNlpService.extractName(message); if (dn != null && !KEYWORD_DEPT.equals(dn)) label.append(dn); }
                    if (hasSalaryFilter) label.append("薪资").append(threshold > 0 ? (threshold + (threshold2 > threshold ? "-" + threshold2 : "") + " ") : "");
                    if (hasDateFilter && threshold >= 2000) label.append(threshold).append("年");
                    if (label.length() == 0) label.append("员工");

                    if (filtered.isEmpty()) {
                        return "没有符合条件的" + label.toString() + "。";
                    }

                    if (isCountQuery) {
                        return label.toString() + "共 " + filtered.size() + " 人。";
                    }

                    StringBuilder sb = new StringBuilder();
                    if (!isListQuery) sb.append("符合条件的").append(label).append("：\n");
                    else sb.append(label).append("列表：\n");
                    for (Emp emp : filtered) {
                        sb.append("- ").append(emp.getName())
                          .append("，职位：").append(getJobName(emp.getJob()))
                          .append("，部门：").append(emp.getDeptName());
                        if (hasSalaryFilter || message.contains(KEYWORD_SALARY_FILTER)) sb.append("，薪资：").append(emp.getSalary());
                        if (hasDateFilter) sb.append("，入职：").append(emp.getEntryDate());
                        sb.append("\n");
                    }
                    return sb.toString();
                }

                if (message.contains(KEYWORD_TOTAL) || message.contains(KEYWORD_HOW_MANY) || message.contains(KEYWORD_COUNT)) {
                    EmpQueryParam param = new EmpQueryParam();
                    long total = empService.count(param);
                    return "当前系统共有 " + total + " 名员工。";
                }
                EmpQueryParam listParam = new EmpQueryParam();
                listParam.setPageSize(9999);
                List<Emp> empList = empService.page(listParam).getRows();
                StringBuilder result = new StringBuilder("员工列表：\n");
                for (Emp emp : empList) {
                    result.append("- ").append(emp.getName()).append("，职位：").append(getJobName(emp.getJob()))
                            .append("，部门：").append(emp.getDeptName()).append("\n");
                }
                return result.toString();
            }

            return null;
        } catch (DataAccessException e) {
            log.error("AI查询-数据库操作异常", e);
            throw new AiBizException(AiBizExceptionEnum.DATABASE_ERROR, e);
        } catch (Exception e) {
            log.error("AI查询-未知异常", e);
            throw new AiBizException(AiBizExceptionEnum.BIZ_QUERY_ERROR, e);
        }
    }

    /**
     * 从消息中提取数字阈值（用于比较查询）
     */
    private int extractNumber(String message) {
        java.util.regex.Pattern numPattern = java.util.regex.Pattern.compile("(\\d+)");
        java.util.regex.Matcher numMatcher = numPattern.matcher(message);
        if (numMatcher.find()) {
            try {
                return Integer.parseInt(numMatcher.group(1));
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }

    /**
     * 从消息中提取所有数字（用于区间查询如"5000到10000之间"）
     */
    private int[] extractNumbers(String message) {
        java.util.regex.Pattern numPattern = java.util.regex.Pattern.compile("(\\d+)");
        java.util.regex.Matcher numMatcher = numPattern.matcher(message);
        java.util.ArrayList<Integer> nums = new java.util.ArrayList<>();
        while (numMatcher.find()) {
            try {
                nums.add(Integer.parseInt(numMatcher.group(1)));
            } catch (NumberFormatException ignored) {}
        }
        int[] result = new int[nums.size()];
        for (int i = 0; i < nums.size(); i++) result[i] = nums.get(i);
        return result;
    }

    /**
     * 从消息中提取姓氏（"姓张"→"张"）
     */
    private String extractSurname(String message) {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(KEYWORD_SURNAME + "([\\u4e00-\\u9fa5])");
        java.util.regex.Matcher m = p.matcher(message);
        if (m.find()) return m.group(1);
        return null;
    }

    /**
     * 从消息中提取名字包含的字（"名字里有明"→"明", "含明字"→"明"）
     */
    private String extractNameContains(String message) {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("(?:名字|姓名).{0,3}([\\u4e00-\\u9fa5])");
        java.util.regex.Matcher m = p.matcher(message);
        if (m.find()) return m.group(1);
        return null;
    }

    /**
     * 从消息中提取手机号前缀/后缀
     */
    private String extractPhonePrefix(String message) {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("(\\d{3,4})(?:开头|尾号|结尾|结束)");
        java.util.regex.Matcher m = p.matcher(message);
        if (m.find()) return m.group(1);
        // 也匹配 "138开头" 格式
        p = java.util.regex.Pattern.compile("(\\d{3,4})" + KEYWORD_START_WITH);
        m = p.matcher(message);
        if (m.find()) return m.group(1);
        // "尾号是8888"
        p = java.util.regex.Pattern.compile(KEYWORD_END_WITH + ".{0,2}(\\d{3,4})");
        m = p.matcher(message);
        if (m.find()) return m.group(1);
        return null;
    }

    @Override
    public String handleAdd(String message) {
        try {
            // ========== 学生/班级添加（优先判断） ==========
            boolean hasStuKeyword = message.contains(KEYWORD_STUDENT) || message.contains(KEYWORD_STU) || message.contains(KEYWORD_STU_EN);
            boolean hasClazzKeyword = message.contains(KEYWORD_CLAZZ) || message.contains(KEYWORD_CLAZZ_EN) || message.contains(KEYWORD_CLASS);

            if (hasStuKeyword && !hasClazzKeyword) {
                // 纯学生添加（不含班级关键词）
                String stuName = aiNlpService.extractStuName(message);
                if (stuName == null) {
                    stuName = aiNlpService.extractName(message);
                }
                if (stuName != null && !KEYWORD_STUDENT.equals(stuName) && !KEYWORD_STU.equals(stuName) && !aiNlpService.isInvalidName(stuName)) {
                    Stu existingStu = getStuByName(stuName);
                    if (existingStu != null) {
                        return "学生 '" + stuName + "' 已存在！";
                    }
                    Stu stu = parseStuFromMessage(message);
                    if (stu != null) {
                        stu.setName(stuName);
                        stuService.save(stu);
                        String result = "成功添加学生：" + stuName;
                        if (stu.getClazzId() != null) {
                            result += "，已分配到指定班级";
                        }
                        return result;
                    }
                }
                return "无法解析学生信息，请提供姓名、性别、手机号、班级等信息。";
            }

            if (hasStuKeyword && hasClazzKeyword) {
                // 学生+班级同时出现 → 优先判定为添加学生到班级
                String stuName = aiNlpService.extractStuName(message);
                if (stuName == null) {
                    stuName = aiNlpService.extractName(message);
                }
                if (stuName != null && !KEYWORD_STUDENT.equals(stuName) && !KEYWORD_STU.equals(stuName) && !aiNlpService.isInvalidName(stuName)) {
                    Stu existingStu = getStuByName(stuName);
                    if (existingStu != null) {
                        return "学生 '" + stuName + "' 已存在！";
                    }
                    Stu stu = parseStuFromMessage(message);
                    stu.setName(stuName);
                    stuService.save(stu);
                    String result = "成功添加学生：" + stuName;
                    if (stu.getClazzId() != null) {
                        result += "，已分配到指定班级";
                    }
                    return result;
                }
                // 提取不到学生名，尝试作为添加班级处理
            }

            if (hasClazzKeyword && !hasStuKeyword) {
                String className = aiNlpService.extractClazzName(message);
                if (className == null) {
                    className = aiNlpService.extractName(message);
                }
                if (className != null && !KEYWORD_CLAZZ.equals(className) && !KEYWORD_CLASS.equals(className) && !aiNlpService.isInvalidName(className)) {
                    Clazz existingClazz = getClazzByName(className);
                    if (existingClazz != null) {
                        return "班级 '" + className + "' 已存在！";
                    }
                    Clazz clazz = parseClazzFromMessage(message);
                    if (clazz != null) {
                        clazz.setName(className);
                        clazzService.save(clazz);
                        String result = "成功添加班级：" + className;
                        if (clazz.getRoom() != null) result += "，教室：" + clazz.getRoom();
                        if (clazz.getTeacher() != null) result += "，班主任：" + clazz.getTeacher();
                        return result;
                    }
                    Clazz simpleClazz = new Clazz();
                    simpleClazz.setName(className);
                    clazzService.save(simpleClazz);
                    return "成功添加班级：" + className;
                }
                return "请告诉我需要添加的班级名称，例如：添加班级大数据分析专班";
            }

            // ========== 部门添加 ==========
            if (message.contains(KEYWORD_DEPT) || message.contains(KEYWORD_DEPT_EN)) {
                String tempName = aiNlpService.extractDeptName(message);
                if (tempName == null) {
                    String cleanName = message.replace(KEYWORD_ADD, "").replace(KEYWORD_NEW, "")
                        .replace(KEYWORD_CREATE, "").replace(KEYWORD_DEPT, "").replace(KEYWORD_DEPT_EN, "")
                        .replace("部", "").trim();
                    if (!cleanName.isEmpty()) {
                        tempName = cleanName.contains("部") ? cleanName : cleanName + "部";
                    }
                }
                final String deptName = tempName;
                if (deptName != null && !KEYWORD_DEPT.equals(deptName) && !KEYWORD_DEPT_EN.equalsIgnoreCase(deptName)) {
                    boolean exists = getDeptByName(deptName) != null;
                    if (exists) {
                        return "部门 '" + deptName + "' 已存在！";
                    }
                    Dept dept = new Dept();
                    dept.setName(deptName);
                    deptService.add(dept);
                    return "成功添加部门：" + deptName;
                }
                return "请告诉我需要添加的部门名称，例如：财务部";
            }

            // ========== 员工添加 ==========
            boolean hasStrongEmpKeyword = message.contains(KEYWORD_EMPLOYEE) || message.contains(KEYWORD_EMPLOYEE_EN)
                    || message.contains(KEYWORD_PERSONNEL) || message.contains(KEYWORD_COLLEAGUE);
            boolean hasWeakEmpKeyword = message.contains(KEYWORD_PERSON);
            boolean isEmpAdd = hasStrongEmpKeyword || (hasWeakEmpKeyword && !hasStuKeyword && !hasClazzKeyword);
            if (isEmpAdd) {
                String empName = aiNlpService.extractName(message);
                if (empName != null) {
                    Emp existingEmp = getEmpByName(empName);
                    if (existingEmp != null) {
                        String deptName = aiNlpService.extractDeptName(message);
                        if (deptName != null) {
                            Dept dept = getDeptByName(deptName);
                            if (dept != null) {
                                existingEmp.setDeptId(dept.getId());
                                empService.update(existingEmp);
                                return "成功将员工 '" + empName + "' 添加到 '" + dept.getName() + "'。";
                            }
                            return "未找到部门 '" + deptName + "'，请确认部门名称是否正确。";
                        }
                        return "员工 '" + empName + "' 已存在！如需调整部门，请同时提供部门名称，例如：将" + empName + "调整到财务部。";
                    }
                    Emp emp = aiNlpService.parseEmpFromMessage(message);
                    if (emp != null) {
                        empService.save(emp);
                        return "成功添加员工：" + emp.getName();
                    }
                }
                return "无法解析员工信息，请提供姓名、性别、手机号等信息。";
            }

            return null;
        } catch (DataAccessException e) {
            log.error("AI添加-数据库操作异常", e);
            throw new AiBizException(AiBizExceptionEnum.DATABASE_ERROR, e);
        } catch (Exception e) {
            log.error("AI添加-未知异常", e);
            throw new AiBizException(AiBizExceptionEnum.BIZ_ADD_ERROR, e);
        }
    }

    @Override
    public String handleUpdate(String message) {
        try {
            // ========== 学生/班级修改（优先判断） ==========
            boolean hasStuKeyword = message.contains(KEYWORD_STUDENT) || message.contains(KEYWORD_STU) || message.contains(KEYWORD_STU_EN);
            boolean hasClazzKeyword = message.contains(KEYWORD_CLAZZ) || message.contains(KEYWORD_CLAZZ_EN) || message.contains(KEYWORD_CLASS);

            if (hasStuKeyword && !hasClazzKeyword) {
                // 纯学生修改
                String stuName = aiNlpService.extractStuName(message);
                if (stuName == null) {
                    stuName = aiNlpService.extractName(message);
                }
                if (stuName != null && !KEYWORD_STUDENT.equals(stuName) && !KEYWORD_STU.equals(stuName) && !aiNlpService.isInvalidName(stuName)) {
                    Stu stu = getStuByName(stuName);
                    if (stu != null) {
                        String newPhone = extractPhone(message);
                        if (newPhone != null) {
                            stu.setPhone(newPhone);
                            stuService.update(stu);
                            return "成功修改学生 " + stuName + " 的手机号为 " + newPhone;
                        }
                        return "请指定要修改的内容，例如：修改学生" + stuName + "的手机号为XXX。";
                    }
                    return "未找到学生：" + stuName;
                }
            }

            if (hasStuKeyword && hasClazzKeyword) {
                // 学生+班级同时出现 → 优先判定为调整学生班级
                String stuName = aiNlpService.extractStuName(message);
                if (stuName == null) {
                    stuName = aiNlpService.extractName(message);
                }
                if (stuName != null && !KEYWORD_STUDENT.equals(stuName) && !KEYWORD_STU.equals(stuName) && !aiNlpService.isInvalidName(stuName)) {
                    Stu stu = getStuByName(stuName);
                    if (stu != null) {
                        String newClassName = aiNlpService.extractClazzName(message);
                        if (newClassName != null && !aiNlpService.isInvalidName(newClassName)) {
                            Clazz clazz = getClazzByName(newClassName);
                            if (clazz != null) {
                                stu.setClazzId(clazz.getId());
                                stuService.update(stu);
                                return "成功将学生 " + stuName + " 调整到 " + newClassName;
                            }
                            return "未找到班级 '" + newClassName + "'，请确认班级名称是否正确。";
                        }
                        String newPhone = extractPhone(message);
                        if (newPhone != null) {
                            stu.setPhone(newPhone);
                            stuService.update(stu);
                            return "成功修改学生 " + stuName + " 的手机号为 " + newPhone;
                        }
                        return "请指定要修改的内容，例如：修改学生" + stuName + "的班级为XXX，或修改手机号为XXX。";
                    }
                    return "未找到学生：" + stuName;
                }
            }

            if (hasClazzKeyword && !hasStuKeyword) {
                String className = aiNlpService.extractClazzName(message);
                if (className != null && !KEYWORD_CLAZZ.equals(className) && !KEYWORD_CLASS.equals(className) && !aiNlpService.isInvalidName(className)) {
                    Clazz clazz = getClazzByName(className);
                    if (clazz != null) {
                        boolean updated = false;
                        // 修改班主任
                        String teacherName = extractTeacherName(message);
                        if (teacherName != null) {
                            clazz.setTeacher(teacherName);
                            updated = true;
                        }
                        // 修改教室
                        String room = extractRoom(message);
                        if (room != null) {
                            clazz.setRoom(room);
                            updated = true;
                        }
                        if (updated) {
                            clazzService.update(clazz);
                            return "成功修改班级 '" + className + "' 的信息。";
                        }
                        return "请指定要修改的内容，例如：修改班级" + className + "的班主任为XXX，或教室为XXX。";
                    }
                    return "未找到班级：" + className;
                }
            }

            // ========== 员工修改 ==========
            boolean hasStrongEmpKeyword = message.contains(KEYWORD_EMPLOYEE) || message.contains(KEYWORD_EMPLOYEE_EN)
                    || message.contains(KEYWORD_PERSONNEL) || message.contains(KEYWORD_COLLEAGUE);
            boolean hasWeakEmpKeyword = message.contains(KEYWORD_PERSON);
            boolean isEmpUpdate = hasStrongEmpKeyword || (hasWeakEmpKeyword && !hasStuKeyword && !hasClazzKeyword);
            if (isEmpUpdate) {
                String empName = aiNlpService.extractName(message);
                if (empName != null) {
                    Emp emp = getEmpByName(empName);
                    if (emp != null) {
                        String newDeptName = aiNlpService.extractDeptName(message);
                        if (newDeptName != null) {
                            Dept dept = getDeptByName(newDeptName);
                            if (dept != null) {
                                emp.setDeptId(dept.getId());
                                empService.update(emp);
                                return "成功将员工 " + emp.getName() + " 调整到 " + dept.getName();
                            }
                        }
                        return "未找到目标部门，请确认部门名称是否正确。";
                    }
                    return "未找到员工：" + empName;
                }
            }
            return null;
        } catch (DataAccessException e) {
            log.error("AI修改-数据库操作异常", e);
            throw new AiBizException(AiBizExceptionEnum.DATABASE_ERROR, e);
        } catch (Exception e) {
            log.error("AI修改-未知异常", e);
            throw new AiBizException(AiBizExceptionEnum.BIZ_UPDATE_ERROR, e);
        }
    }

    @Override
    public String handleDelete(String message) {
        try {
            // ========== 学生/班级删除（优先判断） ==========
            boolean hasStuKeyword = message.contains(KEYWORD_STUDENT) || message.contains(KEYWORD_STU) || message.contains(KEYWORD_STU_EN);
            boolean hasClazzKeyword = message.contains(KEYWORD_CLAZZ) || message.contains(KEYWORD_CLAZZ_EN) || message.contains(KEYWORD_CLASS);

            if (hasStuKeyword && !hasClazzKeyword) {
                // 纯学生删除
                String stuName = aiNlpService.extractStuName(message);
                if (stuName == null) {
                    stuName = aiNlpService.extractName(message);
                }
                if (stuName != null && !KEYWORD_STUDENT.equals(stuName) && !KEYWORD_STU.equals(stuName) && !aiNlpService.isInvalidName(stuName)) {
                    Stu stu = getStuByName(stuName);
                    if (stu != null) {
                        stuService.delete(stu.getId());
                        return "成功删除学生：" + stu.getName();
                    }
                    StuQueryParam allParam = new StuQueryParam();
                    allParam.setPageSize(9999);
                    List<Stu> allStus = stuService.page(allParam).getRows();
                    return "未找到名为 '" + stuName + "' 的学生，无法执行删除操作。数据库中的学生列表：\n" +
                        allStus.stream().map(s -> "- " + s.getName()).collect(Collectors.joining("\n"));
                }
                return "请明确指定要删除的学生姓名。";
            }

            if (hasStuKeyword && hasClazzKeyword) {
                // 学生+班级同时出现 → 优先删除学生
                String stuName = aiNlpService.extractStuName(message);
                if (stuName == null) {
                    stuName = aiNlpService.extractName(message);
                }
                if (stuName != null && !KEYWORD_STUDENT.equals(stuName) && !KEYWORD_STU.equals(stuName) && !aiNlpService.isInvalidName(stuName)) {
                    Stu stu = getStuByName(stuName);
                    if (stu != null) {
                        stuService.delete(stu.getId());
                        return "成功删除学生：" + stu.getName();
                    }
                    return "未找到名为 '" + stuName + "' 的学生。";
                }
            }

            if (hasClazzKeyword && !hasStuKeyword) {
                String className = aiNlpService.extractClazzName(message);
                if (className != null && !KEYWORD_CLAZZ.equals(className) && !KEYWORD_CLASS.equals(className) && !aiNlpService.isInvalidName(className)) {
                    Clazz clazz = getClazzByName(className);
                    if (clazz != null) {
                        clazzService.delete(clazz.getId());
                        return "成功删除班级：" + className;
                    }
                    return "未找到名为 '" + className + "' 的班级，无法执行删除操作。";
                }
                return "请明确指定要删除的班级名称。";
            }

            // ========== 员工删除 ==========
            boolean hasStrongEmpKeyword = message.contains(KEYWORD_EMPLOYEE) || message.contains(KEYWORD_EMPLOYEE_EN)
                    || message.contains(KEYWORD_PERSONNEL) || message.contains(KEYWORD_COLLEAGUE);
            boolean hasWeakEmpKeyword = message.contains(KEYWORD_PERSON);
            boolean isEmpDelete = hasStrongEmpKeyword || (hasWeakEmpKeyword && !hasStuKeyword && !hasClazzKeyword)
                    || message.contains(KEYWORD_ACCOUNT) || message.contains(KEYWORD_PERMISSION);
            if (isEmpDelete) {
                String empName = aiNlpService.extractName(message);
                log.debug("提取到的员工姓名：{}", empName);
                if (empName != null) {
                    Emp emp = getEmpByName(empName);
                    log.debug("查询到的员工：{}", emp != null ? emp.getName() : "null");
                    if (emp != null) {
                        List<Integer> ids = new ArrayList<>();
                        ids.add(emp.getId());
                        empService.delete(ids);
                        return "成功删除员工：" + emp.getName();
                    }
                    EmpQueryParam allParam = new EmpQueryParam();
                    allParam.setPageSize(9999);
                    List<Emp> allEmps = empService.page(allParam).getRows();
                    log.debug("所有员工姓名列表：{}", allEmps.stream().map(Emp::getName).collect(Collectors.toList()));
                    return "未找到名为 '" + empName + "' 的员工，无法执行删除操作。数据库中的员工列表：\n" +
                        allEmps.stream().map(e -> "- " + e.getName()).collect(Collectors.joining("\n"));
                }
                return "请明确指定要删除的员工姓名。";
            }

            // ========== 部门删除 ==========
            if (message.contains(KEYWORD_DEPT) || message.contains(KEYWORD_DEPT_EN)) {
                String deptName = aiNlpService.extractName(message);
                if (deptName != null) {
                    Dept dept = getDeptByName(deptName);
                    if (dept != null) {
                        deptService.deleteById(dept.getId());
                        return "成功删除部门：" + deptName;
                    }
                    return "未找到名为 '" + deptName + "' 的部门，无法执行删除操作。";
                }
                return "请明确指定要删除的部门名称。";
            }

            return "请明确指定要删除的对象（员工、部门、学生或班级）及其名称。";
        } catch (DataAccessException e) {
            log.error("AI删除-数据库操作异常", e);
            throw new AiBizException(AiBizExceptionEnum.DATABASE_ERROR, e);
        } catch (Exception e) {
            log.error("AI删除-未知异常", e);
            throw new AiBizException(AiBizExceptionEnum.BIZ_DELETE_ERROR, e);
        }
    }

    @Override
    public Emp getEmpByName(String empName) {
        if (empName == null || empName.isEmpty()) {
            return null;
        }
        EmpQueryParam param = new EmpQueryParam();
        param.setName(empName);
        param.setPageSize(1);
        List<Emp> empList = empService.page(param).getRows();
        return empList.isEmpty() ? null : empList.get(0);
    }

    @Override
    public Dept getDeptByName(String deptName) {
        if (deptName == null || deptName.isEmpty()) {
            return null;
        }
        List<Dept> deptList = deptService.findAll();
        return deptList.stream()
            .filter(d -> d.getName().contains(deptName))
            .findFirst().orElse(null);
    }

    @Override
    public Stu getStuByName(String stuName) {
        if (stuName == null || stuName.isEmpty()) {
            return null;
        }
        StuQueryParam param = new StuQueryParam();
        param.setName(stuName);
        param.setPageSize(1);
        List<Stu> stuList = stuService.page(param).getRows();
        return stuList.isEmpty() ? null : stuList.get(0);
    }

    @Override
    public Clazz getClazzByName(String clazzName) {
        if (clazzName == null || clazzName.isEmpty()) {
            return null;
        }
        return clazzService.findByName(clazzName);
    }

    private String getJobName(Integer job) {
        Map<Integer, String> jobMapping = aiProperties.getJobMapping();
        if (jobMapping == null || job == null) {
            return "未知";
        }
        return jobMapping.getOrDefault(job, "未知");
    }

    /**
     * 从消息中提取职位名称
     */
    private String extractJobName(String message) {
        Map<Integer, String> jobMapping = aiProperties.getJobMapping();
        if (jobMapping == null) {
            return null;
        }
        for (String jobName : jobMapping.values()) {
            if (message.contains(jobName)) {
                return jobName;
            }
        }
        return null;
    }

    /**
     * 根据职位名称获取职位编码
     */
    private Integer getJobCodeByName(String jobName) {
        Map<Integer, String> jobMapping = aiProperties.getJobMapping();
        if (jobMapping == null || jobName == null) {
            return null;
        }
        for (Map.Entry<Integer, String> entry : jobMapping.entrySet()) {
            if (jobName.equals(entry.getValue())) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * 从消息中解析学生信息
     */
    private Stu parseStuFromMessage(String message) {
        Stu stu = new Stu();
        if (message.contains(GENDER_MALE)) {
            stu.setGender(1);
        } else if (message.contains(GENDER_FEMALE)) {
            stu.setGender(2);
        }
        String phone = extractPhone(message);
        if (phone != null) {
            stu.setPhone(phone);
        }
        String className = aiNlpService.extractClazzName(message);
        if (className != null && !aiNlpService.isInvalidName(className)) {
            Clazz clazz = getClazzByName(className);
            if (clazz != null) {
                stu.setClazzId(clazz.getId());
            }
        }
        stu.setStatus("在读");
        stu.setEnrollDate(LocalDate.now());
        return stu;
    }

    /**
     * 从消息中解析班级信息
     */
    private Clazz parseClazzFromMessage(String message) {
        Clazz clazz = new Clazz();
        String teacherName = extractTeacherName(message);
        if (teacherName != null) {
            clazz.setTeacher(teacherName);
        }
        String room = extractRoom(message);
        if (room != null) {
            clazz.setRoom(room);
        }
        clazz.setStatus("未开课");
        return clazz;
    }

    /**
     * 从消息中提取手机号
     */
    private String extractPhone(String message) {
        java.util.regex.Pattern phonePattern = java.util.regex.Pattern.compile("1[3-9]\\d{9}");
        java.util.regex.Matcher phoneMatcher = phonePattern.matcher(message);
        if (phoneMatcher.find()) {
            return phoneMatcher.group();
        }
        return null;
    }

    /**
     * 从消息中提取班主任姓名
     */
    private String extractTeacherName(String message) {
        java.util.regex.Pattern teacherPattern = java.util.regex.Pattern.compile("(?:班主任|老师|讲师)[：:是为]?\\s*([\\u4e00-\\u9fa5]{2,4})");
        java.util.regex.Matcher teacherMatcher = teacherPattern.matcher(message);
        if (teacherMatcher.find()) {
            return teacherMatcher.group(1);
        }
        return null;
    }

    /**
     * 从消息中提取教室名称
     */
    private String extractRoom(String message) {
        java.util.regex.Pattern roomPattern = java.util.regex.Pattern.compile("(?:教室|机房|实验室)[：:是为]?\\s*([\\u4e00-\\u9fa5a-zA-Z0-9\\-]+)");
        java.util.regex.Matcher roomMatcher = roomPattern.matcher(message);
        if (roomMatcher.find()) {
            return roomMatcher.group(1);
        }
        return null;
    }
}
