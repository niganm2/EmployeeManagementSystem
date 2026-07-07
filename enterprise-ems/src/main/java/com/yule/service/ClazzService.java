package com.yule.service;

import com.yule.pojo.Clazz;
import com.yule.pojo.ClazzQueryParam;
import com.yule.pojo.PageResult;

public interface ClazzService {
    PageResult<Clazz> page(ClazzQueryParam clazzQueryParam);

    Clazz findByName(String name);

    void save(Clazz clazz);

    Clazz findById(Integer id);

    void update(Clazz clazz);

    void delete(Integer id);
}
