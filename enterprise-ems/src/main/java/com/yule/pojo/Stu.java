package com.yule.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Stu {
    private Integer id;
    private String name;
    private Integer gender;
    private String phone;
    private String idCard;
    private String address;
    private LocalDate birthday;
    private Integer clazzId;
    private String clazzName;
    private LocalDate enrollDate;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
