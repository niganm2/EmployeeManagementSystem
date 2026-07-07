package com.yule.pojo;

import lombok.Data;

@Data
public class AiContext {

    private String empName;

    private String deptName;

    private String stuName;

    private String clazzName;

    public boolean hasEmp() {
        return empName != null && !empName.isEmpty();
    }

    public boolean hasDept() {
        return deptName != null && !deptName.isEmpty();
    }

    public boolean hasStu() {
        return stuName != null && !stuName.isEmpty();
    }

    public boolean hasClazz() {
        return clazzName != null && !clazzName.isEmpty();
    }

    public boolean isEmpty() {
        return !hasEmp() && !hasDept() && !hasStu() && !hasClazz();
    }
}
