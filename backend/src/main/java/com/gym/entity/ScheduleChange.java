package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("schedule_change")
public class ScheduleChange {
    private Long id;
    private Long courseId;
    private String courseName;
    private Long coachId;
    private String coachName;
    private LocalDateTime oldTime;
    private LocalDateTime newTime;
    private String reason;
    private String status;
    private String handleRemark;
    private LocalDateTime createTime;
}
