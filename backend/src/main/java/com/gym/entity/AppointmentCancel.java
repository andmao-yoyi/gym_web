package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("appointment_cancel")
public class AppointmentCancel {
    private Long id;
    private Long appointmentId;
    private Long userId;
    private String userName;
    private Long coachId;
    private String coachName;
    private String reason;
    private String status;
    private String handleRemark;
    private LocalDateTime createTime;
}
