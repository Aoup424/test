package com.xdy.houduan.controller;

import com.xdy.houduan.common.Result;
import com.xdy.houduan.model.Product;
import com.xdy.houduan.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping("/add")
    public Result<Product> add(@RequestBody Product product) {
        Product saved = productService.save(product);
        return Result.success("添加成功", saved);
    }

    @PostMapping("/update")
    public Result<Product> update(@RequestBody Product product) {
        Product updated = productService.update(product);
        return Result.success("更新成功", updated);
    }

    @PostMapping("/edit")
    public Result<Product> edit(@RequestBody Product product) {
        Product updated = productService.update(product);
        return Result.success("更新成功", updated);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        productService.deleteById(id);
        return Result.success("删除成功", null);
    }
}
