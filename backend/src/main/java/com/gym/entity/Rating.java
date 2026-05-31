package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("rating")
public class Rating {
    private Long id;
    private Long userId;
    private String userName;
    private String targetType;
    private Long targetId;
    private String targetName;
    private Integer score;
    private String content;
    private LocalDateTime createTime;
}
