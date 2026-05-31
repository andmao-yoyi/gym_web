package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.BizException;
import com.gym.common.PasswordUtils;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.Coach;
import com.gym.mapper.CoachMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/coach")
public class CoachController {

    @Autowired private CoachMapper coachMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String name,
                     @RequestParam(required = false) String specialty) {
        QueryWrapper<Coach> w = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) w.like("name", name);
        if (specialty != null && !specialty.isEmpty()) w.like("specialty", specialty);
        w.orderByDesc("id");
        Page<Coach> p = coachMapper.selectPage(new Page<>(pageNum, pageSize), w);
        p.getRecords().forEach(c -> c.setPassword(null));
        return R.ok(p);
    }

    @GetMapping("/list")
    public R<?> list() {
        return R.ok(coachMapper.selectList(new QueryWrapper<Coach>().eq("status", 1)));
    }

    @GetMapping("/{id}")
    public R<?> get(@PathVariable Long id) {
        Coach c = coachMapper.selectById(id);
        if (c != null) c.setPassword(null);
        return R.ok(c);
    }

    @PostMapping
    public R<?> add(@RequestBody Coach c) {
        Long exist = coachMapper.selectCount(new QueryWrapper<Coach>().eq("username", c.getUsername()));
        if (exist > 0) throw new BizException("账号已存在");
        c.setPassword(PasswordUtils.md5(c.getPassword() == null ? "123456" : c.getPassword()));
        if (c.getStatus() == null) c.setStatus(1);
        coachMapper.insert(c);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody Coach c) {
        if (c.getPassword() != null && !c.getPassword().isEmpty() && c.getPassword().length() < 32) {
            c.setPassword(PasswordUtils.md5(c.getPassword()));
        } else {
            c.setPassword(null);
        }
        coachMapper.updateById(c);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        coachMapper.deleteById(id);
        return R.ok();
    }

    @GetMapping("/me")
    public R<?> me() {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        Coach c = coachMapper.selectById(lu.getId());
        if (c != null) c.setPassword(null);
        return R.ok(c);
    }
}
