package com.yule.controller;

import com.yule.pojo.Result;
import com.yule.pojo.Stu;
import com.yule.pojo.StuQueryParam;
import com.yule.service.StuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/stus")
public class StuController {
    @Autowired
    private StuService stuService;

    @GetMapping
    public Result page(StuQueryParam param) {
        log.info("分页查询学生：{}", param);
        return Result.success(stuService.page(param));
    }

    @PostMapping
    public Result save(@RequestBody Stu stu) {
        log.info("添加学生：{}", stu);
        stuService.save(stu);
        return Result.success();
    }

    @GetMapping("{id}")
    public Result findById(@PathVariable Integer id) {
        log.info("查询学生：{}", id);
        return Result.success(stuService.findById(id));
    }

    @PutMapping
    public Result update(@RequestBody Stu stu) {
        log.info("修改学生：{}", stu);
        stuService.update(stu);
        return Result.success();
    }

    @DeleteMapping("{id}")
    public Result delete(@PathVariable Integer id) {
        log.info("删除学生：{}", id);
        stuService.delete(id);
        return Result.success();
    }

    @DeleteMapping
    public Result deleteByIds(@RequestBody List<Integer> ids) {
        log.info("批量删除学生：{}", ids);
        stuService.deleteByIds(ids);
        return Result.success();
    }
}
