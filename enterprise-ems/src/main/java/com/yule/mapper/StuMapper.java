package com.yule.mapper;

import com.yule.pojo.Stu;
import com.yule.pojo.StuQueryParam;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface StuMapper {
    List<Stu> list(StuQueryParam param);

    Long countByCondition(StuQueryParam param);

    Long countByClazzId(@Param("clazzId") Integer clazzId);

    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into stu(name, gender, phone, id_card, address, birthday, clazz_id, enroll_date, status, create_time, update_time) " +
            "values(#{name}, #{gender}, #{phone}, #{idCard}, #{address}, #{birthday}, #{clazzId}, #{enrollDate}, #{status}, #{createTime}, #{updateTime})")
    void insert(Stu stu);

    @Select("select s.*, c.name as clazzName from stu s left join clazz c on s.clazz_id = c.id where s.id = #{id}")
    Stu findById(Integer id);

    @Update("update stu set name=#{name}, gender=#{gender}, phone=#{phone}, id_card=#{idCard}, address=#{address}, " +
            "birthday=#{birthday}, clazz_id=#{clazzId}, enroll_date=#{enrollDate}, status=#{status}, update_time=#{updateTime} where id=#{id}")
    void update(Stu stu);

    @Delete("delete from stu where id = #{id}")
    void delete(Integer id);

    void deleteByIds(@Param("ids") List<Integer> ids);
}
