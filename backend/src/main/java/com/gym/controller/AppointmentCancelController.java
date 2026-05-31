package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.BizException;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.AppointmentCancel;
import com.gym.entity.CoachAppointment;
import com.gym.mapper.AppointmentCancelMapper;
import com.gym.mapper.CoachAppointmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/appointment-cancel")
public class AppointmentCancelController {

    @Autowired private AppointmentCancelMapper cancelMapper;
    @Autowired private CoachAppointmentMapper apptMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String status,
                     @RequestParam(required = false) String userName) {
        QueryWrapper<AppointmentCancel> w = new QueryWrapper<>();
        if (status != null && !status.isEmpty()) w.eq("status", status);
        if (userName != null && !userName.isEmpty()) w.like("user_name", userName);
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu != null) {
            if ("user".equals(lu.getRole())) w.eq("user_id", lu.getId());
            else if ("coach".equals(lu.getRole())) w.eq("coach_id", lu.getId());
        }
        w.orderByDesc("id");
        return R.ok(cancelMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @PostMapping
    public R<?> apply(@RequestBody AppointmentCancel c) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        CoachAppointment a = apptMapper.selectById(c.getAppointmentId());
        if (a == null) throw new BizException("预约不存在");
        c.setUserId(a.getUserId());
        c.setUserName(a.getUserName());
        c.setCoachId(a.getCoachId());
        c.setCoachName(a.getCoachName());
        c.setStatus("待审核");
        cancelMapper.insert(c);
        return R.ok();
    }

    @PutMapping("/audit")
    public R<?> audit(@RequestBody AppointmentCancel body) {
        AppointmentCancel c = cancelMapper.selectById(body.getId());
        if (c == null) throw new BizException("记录不存在");
        c.setStatus(body.getStatus());
        c.setHandleRemark(body.getHandleRemark());
        cancelMapper.updateById(c);
        if ("已通过".equals(body.getStatus())) {
            CoachAppointment a = apptMapper.selectById(c.getAppointmentId());
            if (a != null) { a.setStatus("已取消"); apptMapper.updateById(a); }
        }
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) { cancelMapper.deleteById(id); return R.ok(); }
}
