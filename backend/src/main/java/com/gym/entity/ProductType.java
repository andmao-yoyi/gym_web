package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("product_type")
public class ProductType {
    private Long id;
    private String name;
    private Integer sort;
    private LocalDateTime createTime;
}
