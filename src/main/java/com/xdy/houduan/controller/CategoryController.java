package com.xdy.houduan.controller;

import com.xdy.houduan.common.Result;
import com.xdy.houduan.model.Category;
import com.xdy.houduan.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @PostMapping("/add")
    public Result<Category> add(@RequestBody Category category) {
        Category saved = categoryService.save(category);
        return Result.success("添加成功", saved);
    }

    @PostMapping("/update")
    public Result<Category> update(@RequestBody Category category) {
        Category updated = categoryService.update(category);
        return Result.success("更新成功", updated);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        categoryService.deleteById(id);
        return Result.success("删除成功", null);
    }
}
