package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.R;
import com.gym.entity.ProductType;
import com.gym.mapper.ProductTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product-type")
public class ProductTypeController {

    @Autowired private ProductTypeMapper mapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String name) {
        QueryWrapper<ProductType> w = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) w.like("name", name);
        w.orderByAsc("sort");
        return R.ok(mapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @GetMapping("/list")
    public R<?> list() { return R.ok(mapper.selectList(new QueryWrapper<ProductType>().orderByAsc("sort"))); }

    @PostMapping public R<?> add(@RequestBody ProductType t) { mapper.insert(t); return R.ok(); }
    @PutMapping public R<?> update(@RequestBody ProductType t) { mapper.updateById(t); return R.ok(); }
    @DeleteMapping("/{id}") public R<?> delete(@PathVariable Long id) { mapper.deleteById(id); return R.ok(); }
}
