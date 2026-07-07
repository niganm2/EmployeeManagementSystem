package com.yule.controller;

import com.yule.anno.Log;
import com.yule.pojo.Emp;
import com.yule.pojo.LoginInfo;
import com.yule.pojo.Result;
import com.yule.service.EmpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
public class LoginController {
    @Autowired
    private EmpService empService;

//    @Log // 添加注解自定义的注解
    @PostMapping("/login")
    public Result doLogin(@RequestBody Emp emp) {
        log.info("登录：{}", emp);
        LoginInfo login = empService.login(emp);
        if (login != null) {
            return Result.success(login);
        }
        return Result.error("用户名或密码错误");
    }

}
