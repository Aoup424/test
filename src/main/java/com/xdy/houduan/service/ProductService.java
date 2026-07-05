package com.xdy.houduan.service;

import com.github.pagehelper.PageInfo;
import com.xdy.houduan.model.Product;

import java.util.List;

public interface ProductService {

    List<Product> findAllWithCategory();

    Product findByIdWithCategory(Integer id);

    Product save(Product product);

    Product update(Product product);

    void deleteById(Integer id);

    long count();

    java.util.List<Product> search(String name, Integer catId, Double minPrice, Double maxPrice);
}
