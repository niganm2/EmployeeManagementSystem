package com.yule.mapper;

import com.yule.pojo.Clazz;
import com.yule.pojo.ClazzQueryParam;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ClazzMapper {
    List<Clazz> list(ClazzQueryParam clazzQueryParam);

    Clazz findByName(@Param("name") String name);

    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into clazz(name, room,teacher,begin_time,end_time,status,create_time, update_time) values(#{name},#{room},#{teacher},#{beginTime},#{endTime},#{status},#{createTime},#{updateTime})")
    void insert(Clazz clazz);

    @Select("select * from clazz where id = #{id}")
    Clazz findById(Integer id);

    @Update("update clazz set name=#{name}, room=#{room}, teacher=#{teacher}, begin_time=#{beginTime}, end_time=#{endTime}, status=#{status}, update_time=#{updateTime} where id=#{id}")
    void update(Clazz clazz);

    @Delete("delete from clazz where id = #{id}")
    void delete(Integer id);
}
