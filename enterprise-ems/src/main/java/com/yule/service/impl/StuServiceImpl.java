package com.yule.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.yule.mapper.StuMapper;
import com.yule.pojo.PageResult;
import com.yule.pojo.Stu;
import com.yule.pojo.StuQueryParam;
import com.yule.service.StuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StuServiceImpl implements StuService {
    @Autowired
    private StuMapper stuMapper;

    @Override
    public PageResult<Stu> page(StuQueryParam param) {
        PageHelper.startPage(param.getPage(), param.getPageSize());
        List<Stu> stuList = stuMapper.list(param);
        Page<Stu> page = (Page<Stu>) stuList;
        return new PageResult<>(page.getTotal(), page.getResult());
    }

    @Override
    public Long count(StuQueryParam param) {
        if (param == null) {
            param = new StuQueryParam();
        }
        return stuMapper.countByCondition(param);
    }

    @Override
    public Long countByClazzId(Integer clazzId) {
        if (clazzId == null) {
            return 0L;
        }
        return stuMapper.countByClazzId(clazzId);
    }

    @Override
    public void save(Stu stu) {
        stu.setCreateTime(LocalDateTime.now());
        stu.setUpdateTime(LocalDateTime.now());
        stuMapper.insert(stu);
    }

    @Override
    public Stu findById(Integer id) {
        return stuMapper.findById(id);
    }

    @Override
    public void update(Stu stu) {
        stu.setUpdateTime(LocalDateTime.now());
        stuMapper.update(stu);
    }

    @Override
    public void delete(Integer id) {
        stuMapper.delete(id);
    }

    @Override
    public void deleteByIds(List<Integer> ids) {
        stuMapper.deleteByIds(ids);
    }
}
