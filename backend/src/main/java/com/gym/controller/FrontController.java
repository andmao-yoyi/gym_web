package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.R;
import com.gym.entity.*;
import com.gym.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/front")
public class FrontController {

    @Autowired private CoachMapper coachMapper;
    @Autowired private EquipmentMapper equipmentMapper;
    @Autowired private CourseMapper courseMapper;
    @Autowired private ProductMapper productMapper;
    @Autowired private ProductTypeMapper productTypeMapper;
    @Autowired private NewsMapper newsMapper;
    @Autowired private RatingMapper ratingMapper;

    @GetMapping("/home")
    public R<?> home() {
        Map<String, Object> map = new HashMap<>();
        map.put("coaches", coachMapper.selectList(new QueryWrapper<Coach>().eq("status", 1).last("limit 6")));
        map.put("courses", courseMapper.selectList(new QueryWrapper<Course>().eq("status", 1).last("limit 4")));
        map.put("products", productMapper.selectList(new QueryWrapper<Product>().eq("status", 1).orderByDesc("sales").last("limit 4")));
        map.put("news", newsMapper.selectList(new QueryWrapper<News>().orderByDesc("id").last("limit 4")));
        coachMapper.selectList(null).forEach(c -> c.setPassword(null));
        return R.ok(map);
    }

    @GetMapping("/coach/page")
    public R<?> coachPage(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "8") Integer pageSize,
                          @RequestParam(required = false) String name) {
        QueryWrapper<Coach> w = new QueryWrapper<Coach>().eq("status", 1);
        if (name != null && !name.isEmpty()) w.like("name", name);
        Page<Coach> p = coachMapper.selectPage(new Page<>(pageNum, pageSize), w);
        p.getRecords().forEach(c -> c.setPassword(null));
        return R.ok(p);
    }

    @GetMapping("/coach/{id}")
    public R<?> coachDetail(@PathVariable Long id) {
        Coach c = coachMapper.selectById(id);
        if (c != null) c.setPassword(null);
        return R.ok(c);
    }

    @GetMapping("/equipment/page")
    public R<?> equipmentPage(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "8") Integer pageSize,
                              @RequestParam(required = false) String name) {
        QueryWrapper<Equipment> w = new QueryWrapper<Equipment>().eq("status", 1);
        if (name != null && !name.isEmpty()) w.like("name", name);
        return R.ok(equipmentMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @GetMapping("/equipment/{id}")
    public R<?> equipmentDetail(@PathVariable Long id) { return R.ok(equipmentMapper.selectById(id)); }

    @GetMapping("/course/page")
    public R<?> coursePage(@RequestParam(defaultValue = "1") Integer pageNum,
                           @RequestParam(defaultValue = "8") Integer pageSize,
                           @RequestParam(required = false) String name) {
        QueryWrapper<Course> w = new QueryWrapper<Course>().eq("status", 1);
        if (name != null && !name.isEmpty()) w.like("name", name);
        return R.ok(courseMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @GetMapping("/course/{id}")
    public R<?> courseDetail(@PathVariable Long id) { return R.ok(courseMapper.selectById(id)); }

    @GetMapping("/product/page")
    public R<?> productPage(@RequestParam(defaultValue = "1") Integer pageNum,
                            @RequestParam(defaultValue = "12") Integer pageSize,
                            @RequestParam(required = false) String name,
                            @RequestParam(required = false) Long typeId) {
        QueryWrapper<Product> w = new QueryWrapper<Product>().eq("status", 1);
        if (name != null && !name.isEmpty()) w.like("name", name);
        if (typeId != null) w.eq("type_id", typeId);
        w.orderByDesc("id");
        return R.ok(productMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @GetMapping("/product/{id}")
    public R<?> productDetail(@PathVariable Long id) { return R.ok(productMapper.selectById(id)); }

    @GetMapping("/product-type/list")
    public R<?> typeList() {
        return R.ok(productTypeMapper.selectList(new QueryWrapper<ProductType>().orderByAsc("sort")));
    }

    @GetMapping("/news/page")
    public R<?> newsPage(@RequestParam(defaultValue = "1") Integer pageNum,
                         @RequestParam(defaultValue = "8") Integer pageSize) {
        return R.ok(newsMapper.selectPage(new Page<>(pageNum, pageSize),
                new QueryWrapper<News>().orderByDesc("id")));
    }

    @GetMapping("/news/{id}")
    public R<?> newsDetail(@PathVariable Long id) {
        News n = newsMapper.selectById(id);
        if (n != null) { n.setViews((n.getViews() == null ? 0 : n.getViews()) + 1); newsMapper.updateById(n); }
        return R.ok(n);
    }

    @GetMapping("/rating/list")
    public R<?> ratings(@RequestParam String targetType,
                        @RequestParam Long targetId) {
        return R.ok(ratingMapper.selectList(new QueryWrapper<Rating>()
                .eq("target_type", targetType).eq("target_id", targetId)
                .orderByDesc("id")));
    }
}
