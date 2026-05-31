package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gym.common.BizException;
import com.gym.common.PasswordUtils;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.Admin;
import com.gym.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired private AdminMapper adminMapper;
    @Autowired private UserMapper userMapper;
    @Autowired private CoachMapper coachMapper;
    @Autowired private CourseMapper courseMapper;
    @Autowired private EquipmentMapper equipmentMapper;
    @Autowired private ProductMapper productMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private CoachAppointmentMapper apptMapper;

    @GetMapping("/me")
    public R<?> me() {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null || !"admin".equals(lu.getRole())) throw new BizException(401, "未登录或无权限");
        Admin a = adminMapper.selectById(lu.getId());
        if (a != null) a.setPassword(null);
        return R.ok(a);
    }

    @PutMapping
    public R<?> update(@RequestBody Admin a) {
        if (a.getPassword() != null && !a.getPassword().isEmpty() && a.getPassword().length() < 32) {
            a.setPassword(PasswordUtils.md5(a.getPassword()));
        } else {
            a.setPassword(null);
        }
        adminMapper.updateById(a);
        return R.ok();
    }

    @PostMapping("/password")
    public R<?> changePwd(@RequestBody Map<String, String> body) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        Admin a = adminMapper.selectById(lu.getId());
        if (a == null) throw new BizException("管理员不存在");
        if (!PasswordUtils.matches(body.getOrDefault("oldPassword", ""), a.getPassword()))
            throw new BizException("旧密码不正确");
        a.setPassword(PasswordUtils.md5(body.get("newPassword")));
        adminMapper.updateById(a);
        return R.ok();
    }

    @GetMapping("/stats")
    public R<?> stats() {
        Map<String, Object> map = new HashMap<>();
        map.put("userCount", userMapper.selectCount(null));
        map.put("coachCount", coachMapper.selectCount(null));
        map.put("courseCount", courseMapper.selectCount(null));
        map.put("equipmentCount", equipmentMapper.selectCount(null));
        map.put("productCount", productMapper.selectCount(null));
        map.put("orderCount", orderMapper.selectCount(null));
        map.put("appointmentCount", apptMapper.selectCount(null));
        map.put("pendingAppointment", apptMapper.selectCount(
                new QueryWrapper<com.gym.entity.CoachAppointment>().eq("status", "待确认")));
        return R.ok(map);
    }
}
