package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("message")
public class Message {
    private Long id;
    private Long userId;
    private String userName;
    private String content;
    private String reply;
    private LocalDateTime replyTime;
    private LocalDateTime createTime;
}
