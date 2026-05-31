package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("equipment_rental")
public class EquipmentRental {
    private Long id;
    private Long userId;
    private String userName;
    private Long equipmentId;
    private String equipmentName;
    private Integer days;
    private BigDecimal totalPrice;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String remark;
    private LocalDateTime createTime;
}
