package com.yule.controller;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.yule.pojo.OperateLog;
import com.yule.pojo.OperateLogQueryParam;
import com.yule.pojo.PageResult;
import com.yule.pojo.Result;
import com.yule.mapper.OperateLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/logs")
public class OperateLogController {
    @Autowired
    private OperateLogMapper operateLogMapper;

    @GetMapping
    public Result list(OperateLogQueryParam param) {
        log.info("查询操作日志：{}", param);
        PageHelper.startPage(param.getPage(), param.getPageSize());
        List<OperateLog> logList = operateLogMapper.list();
        Page<OperateLog> page = (Page<OperateLog>) logList;
        return Result.success(new PageResult<>(page.getTotal(), page.getResult()));
    }
}
