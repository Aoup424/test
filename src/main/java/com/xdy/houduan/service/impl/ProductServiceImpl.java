package com.xdy.houduan.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.xdy.houduan.mapper.ProductMapper;
import com.xdy.houduan.model.Product;
import com.xdy.houduan.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    @Cacheable(value = "products", key = "'all'")
    public List<Product> findAllWithCategory() {
        return productMapper.findAllWithCategory();
    }

    @Override
    @Cacheable(value = "products", key = "'id_'+#id", unless = "#result == null")
    public Product findByIdWithCategory(Integer id) {
        return productMapper.findByIdWithCategory(id);
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public Product save(Product product) {
        productMapper.insert(product);
        return product;
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public Product update(Product product) {
        productMapper.update(product);
        return product;
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public void deleteById(Integer id) {
        productMapper.deleteById(id);
    }

    @Override
    @Cacheable(value = "products", key = "'count'", unless = "#result == 0")
    public long count() {
        return productMapper.count();
    }

    @Override
    public List<Product> search(String name, Integer catId, Double minPrice, Double maxPrice) {
        return productMapper.search(name, catId, minPrice, maxPrice, null, null);
    }
}
