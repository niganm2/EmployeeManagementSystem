package com.yule.service;


import com.yule.pojo.JobOption;

import java.util.List;
import java.util.Map;

public interface ReportService {
    JobOption getEmpJobData();

    List<Map<String, Object>> getEmpGenderData();

    List<Map<String, Object>> getEmpDeptData();

    List<Map<String, Object>> getEmpEntryData();
}
