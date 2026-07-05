package com.xdy.houduan.service.impl;

import com.xdy.houduan.mapper.CategoryMapper;
import com.xdy.houduan.model.Category;
import com.xdy.houduan.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    @Cacheable(value = "categories", key = "'all'")
    public List<Category> findAll() {
        return categoryMapper.findAll();
    }

    @Override
    @Cacheable(value = "categories", key = "'id_'+#id", unless = "#result == null")
    public Category findById(Integer id) {
        return categoryMapper.findById(id);
    }

    @Override
    @CacheEvict(value = "categories", allEntries = true)
    public Category save(Category category) {
        categoryMapper.insert(category);
        return category;
    }

    @Override
    @CacheEvict(value = "categories", allEntries = true)
    public Category update(Category category) {
        categoryMapper.update(category);
        return category;
    }

    @Override
    @CacheEvict(value = "categories", allEntries = true)
    public void deleteById(Integer id) {
        categoryMapper.deleteById(id);
    }

    @Override
    @Cacheable(value = "categories", key = "'count'", unless = "#result == 0")
    public long count() {
        return categoryMapper.count();
    }
}
