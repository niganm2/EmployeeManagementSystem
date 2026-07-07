package com.yule.pojo;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class ClazzQueryParam {
    // 条件查询字段
    private String name; // 班级名称（模糊查询）

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate begin; // 结课开始时间

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate end; // 结课结束时间

    // 分页参数（和EmpQueryParam保持一致）
    private Integer page = 1; // 当前页码，默认第1页
    private Integer pageSize = 10; // 每页记录数，默认10条
}
