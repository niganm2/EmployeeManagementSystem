package com.yule.service;

import com.yule.pojo.Emp;
import com.yule.pojo.EmpQueryParam;
import com.yule.pojo.LoginInfo;
import com.yule.pojo.PageResult;

import java.time.LocalDate;
import java.util.List;

public interface EmpService {
    //分页查询
    //page 当前页码
    //pageSize 每页显示的记录数
    PageResult<Emp> page(EmpQueryParam empQueryParam);

    //根据条件统计员工数量（纯计数，不关联部门表）
    Long count(EmpQueryParam empQueryParam);

    //根据部门ID统计员工数量（纯计数，不关联部门表）
    Long countByDeptId(Integer deptId);

    //添加员工
    void save(Emp emp);

    //删除员工
    void delete(List<Integer> ids);

    //根据id查询员工信息
    Emp getInfo(Integer id);

    //修改员工
    void update(Emp emp);

    //员工登录
    LoginInfo login(Emp emp);
}
