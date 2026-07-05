package com.xdy.houduan.service;

import com.xdy.houduan.model.Category;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;

public interface CategoryService {

    @Cacheable(value = "categories", key = "'all'")
    List<Category> findAll();

    @Cacheable(value = "categories", key = "'id_'+#id", unless = "#result == null")
    Category findById(Integer id);

    @CacheEvict(value = "categories", allEntries = true)
    Category save(Category category);

    @CacheEvict(value = "categories", allEntries = true)
    Category update(Category category);

    @CacheEvict(value = "categories", allEntries = true)
    void deleteById(Integer id);

    @Cacheable(value = "categories", key = "'count'", unless = "#result == 0")
    long count();
}
