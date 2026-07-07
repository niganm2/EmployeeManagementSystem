package com.yule.service;

import com.yule.pojo.PageResult;
import com.yule.pojo.Stu;
import com.yule.pojo.StuQueryParam;

import java.util.List;

public interface StuService {
    PageResult<Stu> page(StuQueryParam param);

    Long count(StuQueryParam param);

    Long countByClazzId(Integer clazzId);

    void save(Stu stu);

    Stu findById(Integer id);

    void update(Stu stu);

    void delete(Integer id);

    void deleteByIds(List<Integer> ids);
}
