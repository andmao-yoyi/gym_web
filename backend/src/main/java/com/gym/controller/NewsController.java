package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.R;
import com.gym.entity.News;
import com.gym.mapper.NewsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/news")
public class NewsController {

    @Autowired private NewsMapper mapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String title) {
        QueryWrapper<News> w = new QueryWrapper<>();
        if (title != null && !title.isEmpty()) w.like("title", title);
        w.orderByDesc("id");
        return R.ok(mapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @GetMapping("/{id}")
    public R<?> get(@PathVariable Long id) {
        News n = mapper.selectById(id);
        if (n != null) {
            n.setViews((n.getViews() == null ? 0 : n.getViews()) + 1);
            mapper.updateById(n);
        }
        return R.ok(n);
    }

    @PostMapping public R<?> add(@RequestBody News n) { mapper.insert(n); return R.ok(); }
    @PutMapping public R<?> update(@RequestBody News n) { mapper.updateById(n); return R.ok(); }
    @DeleteMapping("/{id}") public R<?> delete(@PathVariable Long id) { mapper.deleteById(id); return R.ok(); }
}
