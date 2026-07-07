package com.yule.mapper;

import com.yule.pojo.EmpExpr;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface EmpExprMapper {
    //批量插入员工工作经历信息
    void insertBatch(@Param("exprList")List<EmpExpr> exprList);

    void deleteByEmpIds(@Param("empIds") List<Integer> empIds);
}
