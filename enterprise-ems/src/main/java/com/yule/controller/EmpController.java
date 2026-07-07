package com.yule.controller;

import com.yule.pojo.Emp;
import com.yule.pojo.EmpQueryParam;
import com.yule.pojo.PageResult;
import com.yule.pojo.Result;
import com.yule.service.EmpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/emps")
public class EmpController {
    @Autowired
    private EmpService empService;

    //分页查询
    @GetMapping
    public Result page(EmpQueryParam empQueryParam) {
        log.info("分页查询：{},{},{},{},{},{}",empQueryParam);
        PageResult<Emp> pageResult = empService.page(empQueryParam);
        return Result.success(pageResult);
    }

    //添加员工
    @PostMapping
    public Result save(@RequestBody Emp emp) {
        log.info("添加员工：{}", emp);
        empService.save(emp);
        return Result.success();
    }

    //删除员工 :数组接收id
//    @DeleteMapping
//    public Result delete(Integer[] ids) {
//        log.info("删除员工：{}", Arrays.toString(ids));
//        empService.delete(ids);
//        return Result.success();
//    }

    //删除员工 :接收JSON body
    @DeleteMapping
    public Result delete(@RequestBody List<Integer> ids) {
        log.info("删除员工：{}", ids);
        empService.delete(ids);
        return Result.success();
    }

    //根据id查询 员工信息
    @GetMapping("{id}")
    public Result getInfo(@PathVariable Integer id) {
        log.info("根据id查询：{}", id);
        Emp emp = empService.getInfo(id);
        return Result.success(emp);
    }

    //修改员工信息
    @PutMapping
    public Result update(@RequestBody Emp emp) {
        log.info("修改员工信息：{}", emp);
        empService.update(emp);
        return Result.success();
    }

}
