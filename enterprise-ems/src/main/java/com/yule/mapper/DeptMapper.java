package com.yule.mapper;

import com.yule.pojo.Dept;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DeptMapper {
    //查询所有部门信息
    // 方法一：使用注解
//    @Results( {
//            @Result(column = "create_time", property = "createTime"),
//            @Result(column = "update_time", property = "updateTime")
//    })
    @Select("select id, name, create_time, update_time from dept order by update_time desc")
    // 方法二
//    @Select("select id, name, create_time creatTime, update_time updateTime from dept order by update_time desc")
    //方法三：映射配置
    List<Dept> findAll();

    //删除部门信息
    @Delete("delete from dept where id = #{id}")
    void deleteById(Integer id);

    void deleteByIds(@Param("ids") List<Integer> ids);

    //添加部门信息
    @Insert("insert into dept(name, create_time, update_time) values(#{name}, #{createTime}, #{updateTime})")
    void add(Dept dept);

    //修改部门信息
    @Update("update dept set name = #{name}, update_time = #{updateTime} where id = #{id}")
    void update(Dept dept);

    //根据id查询部门信息
    @Select("select id, name, create_time, update_time from dept where id = #{id}")
    Dept findById(Integer id);

    //根据部门名称查询部门信息
    @Select("select id, name, create_time, update_time from dept where name = #{name}")
    Dept selectByName(String name);
}
