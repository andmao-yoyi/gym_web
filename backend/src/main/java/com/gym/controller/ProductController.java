package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.R;
import com.gym.entity.Product;
import com.gym.entity.ProductType;
import com.gym.mapper.ProductMapper;
import com.gym.mapper.ProductTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired private ProductMapper mapper;
    @Autowired private ProductTypeMapper typeMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String name,
                     @RequestParam(required = false) Long typeId) {
        QueryWrapper<Product> w = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) w.like("name", name);
        if (typeId != null) w.eq("type_id", typeId);
        w.orderByDesc("id");
        return R.ok(mapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @GetMapping("/{id}")
    public R<?> get(@PathVariable Long id) { return R.ok(mapper.selectById(id)); }

    @PostMapping
    public R<?> add(@RequestBody Product p) {
        if (p.getTypeId() != null) {
            ProductType t = typeMapper.selectById(p.getTypeId());
            if (t != null) p.setTypeName(t.getName());
        }
        if (p.getStatus() == null) p.setStatus(1);
        if (p.getSales() == null) p.setSales(0);
        mapper.insert(p);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody Product p) {
        if (p.getTypeId() != null) {
            ProductType t = typeMapper.selectById(p.getTypeId());
            if (t != null) p.setTypeName(t.getName());
        }
        mapper.updateById(p);
        return R.ok();
    }

    @DeleteMapping("/{id}") public R<?> delete(@PathVariable Long id) { mapper.deleteById(id); return R.ok(); }
}
