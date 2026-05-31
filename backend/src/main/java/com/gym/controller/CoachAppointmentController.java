package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.BizException;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.Coach;
import com.gym.entity.CoachAppointment;
import com.gym.mapper.CoachAppointmentMapper;
import com.gym.mapper.CoachMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/appointment")
public class CoachAppointmentController {

    @Autowired private CoachAppointmentMapper apptMapper;
    @Autowired private CoachMapper coachMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String userName,
                     @RequestParam(required = false) String coachName,
                     @RequestParam(required = false) String status) {
        QueryWrapper<CoachAppointment> w = new QueryWrapper<>();
        if (userName != null && !userName.isEmpty()) w.like("user_name", userName);
        if (coachName != null && !coachName.isEmpty()) w.like("coach_name", coachName);
        if (status != null && !status.isEmpty()) w.eq("status", status);
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu != null) {
            if ("user".equals(lu.getRole())) w.eq("user_id", lu.getId());
            else if ("coach".equals(lu.getRole())) w.eq("coach_id", lu.getId());
        }
        w.orderByDesc("id");
        return R.ok(apptMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @PostMapping
    public R<?> book(@RequestBody CoachAppointment a) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        Coach c = coachMapper.selectById(a.getCoachId());
        if (c == null) throw new BizException("教练不存在");
        a.setUserId(lu.getId());
        a.setUserName(lu.getUsername());
        a.setCoachName(c.getName());
        if (a.getDuration() == null) a.setDuration(1);
        a.setTotalPrice(c.getPrice().multiply(BigDecimal.valueOf(a.getDuration())));
        a.setStatus("待确认");
        apptMapper.insert(a);
        return R.ok();
    }

    @PutMapping("/confirm/{id}")
    public R<?> confirm(@PathVariable Long id) {
        CoachAppointment a = apptMapper.selectById(id);
        if (a == null) throw new BizException("记录不存在");
        a.setStatus("已确认");
        apptMapper.updateById(a);
        return R.ok();
    }

    @PutMapping("/complete/{id}")
    public R<?> complete(@PathVariable Long id) {
        CoachAppointment a = apptMapper.selectById(id);
        if (a == null) throw new BizException("记录不存在");
        a.setStatus("已完成");
        apptMapper.updateById(a);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) { apptMapper.deleteById(id); return R.ok(); }
}
