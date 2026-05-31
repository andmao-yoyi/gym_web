package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("course_selection")
public class CourseSelection {
    private Long id;
    private Long userId;
    private String userName;
    private Long courseId;
    private String courseName;
    private Long coachId;
    private String coachName;
    private BigDecimal price;
    private String status;
    private LocalDateTime createTime;
}
