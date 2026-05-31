package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gym.common.*;
import com.gym.entity.Admin;
import com.gym.entity.Coach;
import com.gym.entity.User;
import com.gym.mapper.AdminMapper;
import com.gym.mapper.CoachMapper;
import com.gym.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired private AdminMapper adminMapper;
    @Autowired private UserMapper userMapper;
    @Autowired private CoachMapper coachMapper;
    @Autowired private JwtUtils jwtUtils;

    @PostMapping("/login")
    public R<?> login(@RequestBody LoginDto dto) {
        if (dto.getUsername() == null || dto.getPassword() == null)
            throw new BizException("账号或密码不能为空");

        String role = dto.getRole() == null ? "user" : dto.getRole();
        String encoded = PasswordUtils.md5(dto.getPassword());

        Map<String, Object> info = new HashMap<>();

        if ("admin".equals(role)) {
            Admin a = adminMapper.selectOne(new QueryWrapper<Admin>().eq("username", dto.getUsername()));
            if (a == null || !a.getPassword().equalsIgnoreCase(encoded))
                throw new BizException("账号或密码错误");
            info.put("id", a.getId());
            info.put("username", a.getUsername());
            info.put("nickname", a.getNickname());
            info.put("avatar", a.getAvatar());
            info.put("role", "admin");
            info.put("token", jwtUtils.generate(a.getId(), a.getUsername(), "admin"));
            return R.ok(info);
        } else if ("coach".equals(role)) {
            Coach c = coachMapper.selectOne(new QueryWrapper<Coach>().eq("username", dto.getUsername()));
            if (c == null || !c.getPassword().equalsIgnoreCase(encoded))
                throw new BizException("账号或密码错误");
            if (c.getStatus() != null && c.getStatus() == 0) throw new BizException("账号已停用");
            info.put("id", c.getId());
            info.put("username", c.getUsername());
            info.put("nickname", c.getName());
            info.put("avatar", c.getAvatar());
            info.put("role", "coach");
            info.put("token", jwtUtils.generate(c.getId(), c.getUsername(), "coach"));
            return R.ok(info);
        } else {
            User u = userMapper.selectOne(new QueryWrapper<User>().eq("username", dto.getUsername()));
            if (u == null || !u.getPassword().equalsIgnoreCase(encoded))
                throw new BizException("账号或密码错误");
            if (u.getStatus() != null && u.getStatus() == 0) throw new BizException("账号已禁用");
            info.put("id", u.getId());
            info.put("username", u.getUsername());
            info.put("nickname", u.getNickname());
            info.put("avatar", u.getAvatar());
            info.put("role", "user");
            info.put("token", jwtUtils.generate(u.getId(), u.getUsername(), "user"));
            return R.ok(info);
        }
    }

    @PostMapping("/register")
    public R<?> register(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null)
            throw new BizException("账号或密码不能为空");
        Long exist = userMapper.selectCount(new QueryWrapper<User>().eq("username", user.getUsername()));
        if (exist > 0) throw new BizException("账号已存在");
        user.setPassword(PasswordUtils.md5(user.getPassword()));
        if (user.getNickname() == null) user.setNickname(user.getUsername());
        user.setStatus(1);
        userMapper.insert(user);
        return R.ok("注册成功", null);
    }

    public static class LoginDto {
        private String username;
        private String password;
        private String role;
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }
}
