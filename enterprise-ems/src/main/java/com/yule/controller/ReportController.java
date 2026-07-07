package com.yule.controller;

import com.yule.pojo.JobOption;
import com.yule.pojo.Result;
import com.yule.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@Slf4j
@RequestMapping("/report")
public class ReportController {
    @Autowired
    private ReportService reportService;

    //统计所有部门的员工人数信息
    @GetMapping("/empJobData")
    public Result getEmpJobData() {
        log.info("统计所有部门的员工人数信息");
        JobOption jobOption = reportService.getEmpJobData();
        return Result.success(jobOption);
    }

    //性别统计
    @GetMapping("/empGenderData")
    public Result getEmpGenderData() {
        log.info("性别统计");
        List<Map<String, Object>> genderList = reportService.getEmpGenderData();
        return Result.success(genderList);
    }

    //部门统计
    @GetMapping("/empDeptData")
    public Result getEmpDeptData() {
        log.info("部门统计");
        List<Map<String, Object>> deptList = reportService.getEmpDeptData();
        return Result.success(deptList);
    }

    //入职统计
    @GetMapping("/empEntryData")
    public Result getEmpEntryData() {
        log.info("入职统计");
        List<Map<String, Object>> entryList = reportService.getEmpEntryData();
        return Result.success(entryList);
    }
}
