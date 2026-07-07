package com.yule.service.impl;

import com.yule.mapper.EmpMapper;
import com.yule.pojo.JobOption;
import com.yule.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private EmpMapper empMapper;

    @Override
    public JobOption getEmpJobData() {
        //1.调用Mapper查询所有部门的员工人数信息
        List<Map<String, Object>> list = empMapper.countEmpJobData();
        //2.组装数据
//        List<Object> jobList = list.stream().map(dataMap -> dataMap.get("job")).toList();  //jdk16引入
        List<Object> jobList = list.stream()
                .map(dataMap -> dataMap.get("job"))
                .collect(Collectors.toList());
        List<Object> dataList = list.stream()
                .map(dataMap -> dataMap.get("empCount"))
                .collect(Collectors.toList());
        return new JobOption(jobList, dataList);
    }

    @Override
    public List<Map<String, Object>> getEmpGenderData() {
        return empMapper.countEmpGenderData();
    }

    @Override
    public List<Map<String, Object>> getEmpDeptData() {
        return empMapper.countEmpDeptData();
    }

    @Override
    public List<Map<String, Object>> getEmpEntryData() {
        return empMapper.countEmpEntryData();
    }
}
