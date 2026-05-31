package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("news")
public class News {
    private Long id;
    private String title;
    private String cover;
    private String content;
    private String author;
    private Integer views;
    private LocalDateTime createTime;
}
