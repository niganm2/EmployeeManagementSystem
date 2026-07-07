package com.yule.service;

import com.yule.pojo.Clazz;
import com.yule.pojo.Dept;
import com.yule.pojo.Emp;
import com.yule.pojo.Stu;

public interface AiBizService {
    String handleQuery(String message);
    String handleAdd(String message);
    String handleUpdate(String message);
    String handleDelete(String message);
    Emp getEmpByName(String empName);
    Dept getDeptByName(String deptName);
    Stu getStuByName(String stuName);
    Clazz getClazzByName(String clazzName);
}
