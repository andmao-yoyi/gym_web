package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.R;
import com.gym.entity.Equipment;
import com.gym.mapper.EquipmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/equipment")
public class EquipmentController {

    @Autowired private EquipmentMapper equipmentMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String name,
                     @RequestParam(required = false) String category) {
        QueryWrapper<Equipment> w = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) w.like("name", name);
        if (category != null && !category.isEmpty()) w.eq("category", category);
        w.orderByDesc("id");
        return R.ok(equipmentMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @GetMapping("/{id}")
    public R<?> get(@PathVariable Long id) { return R.ok(equipmentMapper.selectById(id)); }

    @PostMapping
    public R<?> add(@RequestBody Equipment e) {
        if (e.getStatus() == null) e.setStatus(1);
        equipmentMapper.insert(e);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody Equipment e) { equipmentMapper.updateById(e); return R.ok(); }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) { equipmentMapper.deleteById(id); return R.ok(); }
}
