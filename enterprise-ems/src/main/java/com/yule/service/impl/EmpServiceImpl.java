package com.yule.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.yule.mapper.EmpExprMapper;
import com.yule.mapper.EmpMapper;
import com.yule.pojo.*;
import com.yule.service.EmpService;
import com.yule.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class EmpServiceImpl implements EmpService {
    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private EmpExprMapper empExprMapper;
    @Autowired
    private EmpLogServiceImpl empLogService;

    //    // 分页查询
//    //原始查询方式
//    @Override
//    public PageResult<Emp> page(Integer page, Integer pageSize) {
//        //1.调用Mapper查询总记录数
//        Long total = empMapper.count();
//        Integer start = (page - 1) * pageSize;
//        //2.分页查询当前页的数据
//        List<Emp> rows = empMapper.list(start, pageSize);
//        //3.封装PageResult并返回
//        return new PageResult<Emp>(total, rows);
//    }

    //基于pageHelper的分页查询
    @Override
    public PageResult<Emp> page(EmpQueryParam empQueryParam) {
        // 新增空参数兜底
        if(empQueryParam == null){
            empQueryParam = new EmpQueryParam();
            empQueryParam.setPage(1);
            empQueryParam.setPageSize(10);
        }
        PageHelper.startPage(empQueryParam.getPage(), empQueryParam.getPageSize());
        List<Emp> empList = empMapper.list(empQueryParam);
        Page<Emp> p = (Page<Emp>) empList;
        return new PageResult<Emp>(p.getTotal(), p.getResult());
    }

    //根据条件统计员工数量（纯计数，不关联部门表）
    @Override
    public Long count(EmpQueryParam empQueryParam) {
        if (empQueryParam == null) {
            empQueryParam = new EmpQueryParam();
        }
        return empMapper.countByCondition(empQueryParam);
    }

    //根据部门ID统计员工数量（纯计数，不关联部门表）
    @Override
    public Long countByDeptId(Integer deptId) {
        if (deptId == null) {
            return 0L;
        }
        return empMapper.countByDeptId(deptId);
    }

    //添加员工
    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void save(Emp emp) {
        try {
            //1.保存基本信息
            emp.setCreateTime(LocalDateTime.now());
            emp.setUpdateTime(LocalDateTime.now());
            empMapper.insert(emp);

            //2.保存员工工作经历信息
            List<EmpExpr> exprList = emp.getExprList();
            if (!CollectionUtils.isEmpty(exprList)) {
                //遍历设置empId
                for (EmpExpr empExpr : exprList) {
                    empExpr.setEmpId(emp.getId());
                }
                //批量插入
                empExprMapper.insertBatch(exprList);
            }
        } finally {
            //记录日志
            EmpLog empLog = new EmpLog(null, LocalDateTime.now(), "添加员工【" + emp + "】");
            empLogService.insertLog(empLog);
        }

    }

    //批量删除员工
    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void delete(List<Integer> ids) {
        //1.删除员工基本信息
        empMapper.deleteByIds(ids);

        //2.删除员工工作经历信息
        empExprMapper.deleteByEmpIds(ids);
    }

    //根据id查询员工信息
    @Override
    public Emp getInfo(Integer id) {
        return empMapper.getById(id);
    }

    //修改员工信息
    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void update(Emp emp) {
        //1.根据id修改员工基本信\
        emp.setUpdateTime(LocalDateTime.now());
        empMapper.updateById(emp);
        //2.根据id修改员工工作经历信息
        //2.1 删除员工工作经历信息
        empExprMapper.deleteByEmpIds(Arrays.asList(emp.getId()));
        //2.2 批量插入员工工作经历信息
        List<EmpExpr> exprList = emp.getExprList();
        if (!CollectionUtils.isEmpty(exprList)) {
            //遍历设置empId
            for (EmpExpr empExpr : exprList) {
                empExpr.setEmpId(emp.getId());
            }
            //批量插入
            empExprMapper.insertBatch(exprList);
        }
    }

    //员工登录
    @Override
    public LoginInfo login(Emp emp) {
        //1.根据用户名查询员工信息
        Emp e = empMapper.getByUsernameAndPassword(emp);
        //2.比较
        if (e != null) {
            log.info("员工登录：{}", e);
            //生成令牌
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", e.getId());
            claims.put("username", e.getUsername());
            String token = JwtUtils.generateToken(claims);
            return new LoginInfo(e.getId(), e.getUsername(), e.getName(), e.getPassword(), token);
        }
        return null;
    }
}
