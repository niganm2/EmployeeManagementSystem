package com.yule.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.yule.mapper.ClazzMapper;
import com.yule.pojo.Clazz;
import com.yule.pojo.ClazzQueryParam;
import com.yule.pojo.PageResult;
import com.yule.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClazzServiceImpl implements ClazzService {
    @Autowired
    private ClazzMapper clazzMapper;

    @Override
    public PageResult<Clazz> page(ClazzQueryParam clazzQueryParam) {
        PageHelper.startPage(clazzQueryParam.getPage(), clazzQueryParam.getPageSize());
        List<Clazz> clazzList = clazzMapper.list(clazzQueryParam);
        Page<Clazz> c = (Page<Clazz>) clazzList;
        return new PageResult<Clazz>(c.getTotal(), c.getResult());
    }

    @Override
    public Clazz findByName(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        return clazzMapper.findByName(name);
    }

    @Override
    public void save(Clazz clazz) {
        clazz.setCreateTime(LocalDateTime.now());
        clazz.setUpdateTime(LocalDateTime.now());
        clazzMapper.insert(clazz);
    }

    @Override
    public Clazz findById(Integer id) {
        return clazzMapper.findById(id);
    }

    @Override
    public void update(Clazz clazz) {
        clazz.setUpdateTime(LocalDateTime.now());
        clazzMapper.update(clazz);
    }

    @Override
    public void delete(Integer id) {
        clazzMapper.delete(id);
    }
}
