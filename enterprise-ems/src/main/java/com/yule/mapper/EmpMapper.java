package com.yule.mapper;

import com.yule.pojo.Emp;
import com.yule.pojo.EmpQueryParam;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface EmpMapper {
    //-----------------------------------原始分页查询-----------------------------------
//    /**
//     * 原始分页查询
//     * @param start
//     * @param pageSize
//     * @return
//     */
//    //查询总记录数
//    @Select("select count(*) from emp e left join dept d on e.dept_id = d.id")
//    Long count();
//
//    //分页查询
//    @Select("select e.*,d.name deptName from emp e left join dept d on e.dept_id = d.id order by e.update_time desc limit #{start},#{pageSize}")
//    List<Emp> list(@Param("start") Integer start, @Param("pageSize") Integer pageSize);


    //-----------------------------------封装分页查询-----------------------------------
    List<Emp> list(EmpQueryParam empQueryParam);

    //根据条件统计员工数量（不关联部门表，性能更优）
    Long countByCondition(EmpQueryParam empQueryParam);

    //根据部门ID统计员工数量（不关联部门表，性能更优）
    Long countByDeptId(@Param("deptId") Integer deptId);

    //添加员工
    @Options(useGeneratedKeys = true, keyProperty = "id")//插入成功后，将id值回填到emp对象中
    @Insert("insert into emp(username, name, gender, phone, job, salary, image, entry_date, dept_id, create_time, update_time) values(#{username}, #{name}, #{gender}, #{phone}, #{job}, #{salary}, #{image}, #{entryDate}, #{deptId}, #{createTime}, #{updateTime})")
    void insert(Emp emp);

    //根据id批量删除员工
    void deleteByIds(@Param("ids") List<Integer> ids);

    //根据id查询员工信息
    Emp getById(@Param("id") Integer id);

    //根据id修改员工信息和工作经历信息
    void updateById(@Param("emp") Emp emp);

    //统计所有部门的员工人数信息
    List<Map<String, Object>> countEmpJobData();

    //统计所有部门的员工人数信息
    List<Map<String, Object>> countEmpGenderData();

    //统计各部门员工人数信息
    List<Map<String, Object>> countEmpDeptData();

    //统计每月入职人数信息
    List<Map<String, Object>> countEmpEntryData();

    @Select("select id, username, name, password from emp where username = #{username} and password = #{password}")
    Emp getByUsernameAndPassword(Emp emp);
}
