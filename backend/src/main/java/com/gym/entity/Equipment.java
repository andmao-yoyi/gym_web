package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("equipment")
public class Equipment {
    private Long id;
    private String name;
    private String category;
    private String cover;
    private Integer stock;
    private BigDecimal rentPrice;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
}
