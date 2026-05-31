package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.Rating;
import com.gym.mapper.RatingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rating")
public class RatingController {

    @Autowired private RatingMapper ratingMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String targetType,
                     @RequestParam(required = false) String targetName,
                     @RequestParam(required = false) String userName) {
        QueryWrapper<Rating> w = new QueryWrapper<>();
        if (targetType != null && !targetType.isEmpty()) w.eq("target_type", targetType);
        if (targetName != null && !targetName.isEmpty()) w.like("target_name", targetName);
        if (userName != null && !userName.isEmpty()) w.like("user_name", userName);
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu != null && "coach".equals(lu.getRole())) {
            w.eq("target_type", "coach").eq("target_id", lu.getId());
        }
        w.orderByDesc("id");
        return R.ok(ratingMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @PostMapping
    public R<?> add(@RequestBody Rating r) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu != null) {
            r.setUserId(lu.getId());
            if (r.getUserName() == null) r.setUserName(lu.getUsername());
        }
        ratingMapper.insert(r);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        ratingMapper.deleteById(id);
        return R.ok();
    }
}
