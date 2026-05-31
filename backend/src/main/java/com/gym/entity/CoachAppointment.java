package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("coach_appointment")
public class CoachAppointment {
    private Long id;
    private Long userId;
    private String userName;
    private String userPhone;
    private Long coachId;
    private String coachName;
    private LocalDateTime appointmentTime;
    private Integer duration;
    private BigDecimal totalPrice;
    private String remark;
    private String status;
    private LocalDateTime createTime;
}
