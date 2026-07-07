package com.yule.service.impl;

import com.yule.mapper.DeptMapper;
import com.yule.pojo.Dept;
import com.yule.service.DeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeptServiceImpl implements DeptService {
    @Autowired
    private DeptMapper deptMapper;

    @Override
    @Cacheable(cacheNames = "dept", key = "'all'")
    public List<Dept> findAll() {
        return deptMapper.findAll();
    }

    @Override
    @CacheEvict(cacheNames = "dept", key = "'all'")
    public void deleteById(Integer id) {
        deptMapper.deleteById(id);
    }

    @Override
    @CacheEvict(cacheNames = "dept", key = "'all'")
    public void deleteByIds(List<Integer> ids) {
        deptMapper.deleteByIds(ids);
    }

    @Override
    @CacheEvict(cacheNames = "dept", key = "'all'")
    public void add(Dept dept) {
        dept.setCreateTime(LocalDateTime.now());
        dept.setUpdateTime(LocalDateTime.now());
        deptMapper.add(dept);
    }

    @Override
    @CacheEvict(cacheNames = "dept", key = "'all'")
    public void update(Dept dept) {
        Dept existDept = deptMapper.selectByName(dept.getName());
        if (existDept != null && !existDept.getId().equals(dept.getId())) {
            throw new RuntimeException("部门名称【" + dept.getName() + "】已存在，请更换名称");
        }
        dept.setUpdateTime(LocalDateTime.now());
        deptMapper.update(dept);
    }

    @Override
    public Dept findById(Integer id) {
        return deptMapper.findById(id);
    }
}
