package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.BizException;
import com.gym.common.PasswordUtils;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.User;
import com.gym.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired private UserMapper userMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String username,
                     @RequestParam(required = false) String nickname) {
        QueryWrapper<User> w = new QueryWrapper<>();
        if (username != null && !username.isEmpty()) w.like("username", username);
        if (nickname != null && !nickname.isEmpty()) w.like("nickname", nickname);
        w.orderByDesc("id");
        Page<User> p = userMapper.selectPage(new Page<>(pageNum, pageSize), w);
        p.getRecords().forEach(u -> u.setPassword(null));
        return R.ok(p);
    }

    @GetMapping("/{id}")
    public R<?> get(@PathVariable Long id) {
        User u = userMapper.selectById(id);
        if (u != null) u.setPassword(null);
        return R.ok(u);
    }

    @PostMapping
    public R<?> add(@RequestBody User u) {
        Long exist = userMapper.selectCount(new QueryWrapper<User>().eq("username", u.getUsername()));
        if (exist > 0) throw new BizException("账号已存在");
        u.setPassword(PasswordUtils.md5(u.getPassword() == null ? "123456" : u.getPassword()));
        if (u.getStatus() == null) u.setStatus(1);
        userMapper.insert(u);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody User u) {
        if (u.getPassword() != null && !u.getPassword().isEmpty() && u.getPassword().length() < 32) {
            u.setPassword(PasswordUtils.md5(u.getPassword()));
        } else {
            u.setPassword(null);
        }
        userMapper.updateById(u);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        userMapper.deleteById(id);
        return R.ok();
    }

    @GetMapping("/me")
    public R<?> me() {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        User u = userMapper.selectById(lu.getId());
        if (u != null) u.setPassword(null);
        return R.ok(u);
    }

    @PostMapping("/password")
    public R<?> changePwd(@RequestBody java.util.Map<String, String> body) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        User u = userMapper.selectById(lu.getId());
        if (u == null) throw new BizException("用户不存在");
        String oldPwd = body.get("oldPassword");
        String newPwd = body.get("newPassword");
        if (!PasswordUtils.matches(oldPwd == null ? "" : oldPwd, u.getPassword()))
            throw new BizException("旧密码不正确");
        u.setPassword(PasswordUtils.md5(newPwd));
        userMapper.updateById(u);
        return R.ok();
    }
}
