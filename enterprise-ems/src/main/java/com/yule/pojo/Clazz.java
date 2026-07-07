package com.yule.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 班级实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Clazz {
    private Integer id;         // 主键ID
    private String name;        // 班级名称
    private String room;        // 教室
    private String teacher;     // 班主任
    private LocalDate beginTime;// 开课时间
    private LocalDate endTime;  // 结课时间
    private String status;      // 班级状态：在读/结课/未开课
    private LocalDateTime createTime;  // 创建时间
    private LocalDateTime updateTime;  // 更新时间
}