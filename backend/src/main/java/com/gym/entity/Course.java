package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("course")
public class Course {
    private Long id;
    private String name;
    private String cover;
    private Long coachId;
    private String coachName;
    private String category;
    private BigDecimal price;
    private Integer quota;
    private Integer enrolled;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
}
