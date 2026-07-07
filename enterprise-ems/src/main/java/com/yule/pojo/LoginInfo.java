package com.yule.pojo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginInfo {
    //分装登录的结果
    private Integer id; //用户ID
    private String username; //用户名
    private String name;
    @JsonIgnore
    private String password; //密码
    private String token; //令牌
}
