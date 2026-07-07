package com.yule.controller;

import com.yule.anno.Log;
import com.yule.pojo.Dept;
import com.yule.pojo.Result;
import com.yule.service.DeptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RequestMapping("/depts")
@RestController
public class DeptController {
    @Autowired
    private DeptService deptService;

    /**
     * 查询所有部门信息
     *
     * @return
     */
//    @RequestMapping(value = "/depts", method = RequestMethod.GET)
    @GetMapping
    public Result list() {
        log.info("查询所有部门信息");
        List<Dept> deptList = deptService.findAll();
        return Result.success(deptList);
    }

    /**
     * 删除部门信息
     * 方式一：比较繁琐，不推荐使用
     */
//    @DeleteMapping
//    public Result delete(HttpServletRequest request) {
//        String id = request.getParameter("id");
//        if (id == null || id.trim().isEmpty()) {
//            return Result.error("删除失败：id不能为空");
//        }
//        Integer idInt = Integer.parseInt(id);
//        log.info("根据ID删除部门信息，本次id={}" + idInt);
//        return Result.success();
//    }
    /**
     * 删除部门信息
     * 方式二：推荐使用
     * 注意事项：一旦声明了@RequestParam注解，那么参数名必须和请求参数名一致，如果不传递，则会报错
     */
//    @DeleteMapping
//    public Result delete(@RequestParam("id") Integer id) {
//        log.info("根据ID删除部门信息，本次id={}" + id);
//        return Result.success();
//    }

    /**
     * 删除部门信息
     * 方式三：推荐使用
     */
    @Log
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        log.info("根据ID删除部门信息，本次id={}" + id);
        deptService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping
    public Result deleteByIds(@RequestBody List<Integer> ids) {
        log.info("批量删除部门：{}", ids);
        deptService.deleteByIds(ids);
        return Result.success();
    }

    /**
     * 新增部门信息
     */
    @Log
    @PostMapping
    public Result add(@RequestBody Dept dept) {
        log.info("新增部门信息：{}" + dept);
        deptService.add(dept);
        return Result.success();
    }

    /**
     * 根据id查询部门信息
     */
    @GetMapping("{id}")
    public Result findById(@PathVariable Integer id) { // @PathVariable("id")当参数名一致时，可以不写("id")
        log.info("根据id查询部门信息：{}" + id);
        return Result.success(deptService.findById(id));
    }

    /**
     * 修改部门信息
     */
    @Log
    @PutMapping
    public Result update(@RequestBody Dept dept) {
        log.info("修改部门信息：{}" + dept);
        deptService.update(dept);
        return Result.success();
    }
}
