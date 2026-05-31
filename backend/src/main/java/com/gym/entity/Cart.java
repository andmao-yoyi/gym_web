package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("cart")
public class Cart {
    private Long id;
    private Long userId;
    private Long productId;
    private String productName;
    private String cover;
    private BigDecimal price;
    private Integer quantity;
    private LocalDateTime createTime;
}
