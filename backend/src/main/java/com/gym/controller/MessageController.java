package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.Message;
import com.gym.mapper.MessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired private MessageMapper messageMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String userName) {
        QueryWrapper<Message> w = new QueryWrapper<>();
        if (userName != null && !userName.isEmpty()) w.like("user_name", userName);
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu != null && "user".equals(lu.getRole())) {
            w.eq("user_id", lu.getId());
        }
        w.orderByDesc("id");
        return R.ok(messageMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @PostMapping
    public R<?> add(@RequestBody Message m) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu != null) {
            m.setUserId(lu.getId());
            if (m.getUserName() == null) m.setUserName(lu.getUsername());
        }
        messageMapper.insert(m);
        return R.ok();
    }

    @PutMapping("/reply")
    public R<?> reply(@RequestBody Message m) {
        m.setReplyTime(LocalDateTime.now());
        messageMapper.updateById(m);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        messageMapper.deleteById(id);
        return R.ok();
    }
}
