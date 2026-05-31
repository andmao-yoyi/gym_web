package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.Course;
import com.gym.mapper.CourseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/course")
public class CourseController {

    @Autowired private CourseMapper courseMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String name,
                     @RequestParam(required = false) String category) {
        QueryWrapper<Course> w = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) w.like("name", name);
        if (category != null && !category.isEmpty()) w.eq("category", category);
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu != null && "coach".equals(lu.getRole())) w.eq("coach_id", lu.getId());
        w.orderByDesc("id");
        return R.ok(courseMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @GetMapping("/{id}")
    public R<?> get(@PathVariable Long id) { return R.ok(courseMapper.selectById(id)); }

    @PostMapping
    public R<?> add(@RequestBody Course c) {
        if (c.getEnrolled() == null) c.setEnrolled(0);
        if (c.getStatus() == null) c.setStatus(1);
        courseMapper.insert(c);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody Course c) { courseMapper.updateById(c); return R.ok(); }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) { courseMapper.deleteById(id); return R.ok(); }
}
