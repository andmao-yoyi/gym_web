package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("coach")
public class Coach {
    private Long id;
    private String username;
    private String password;
    private String name;
    private String gender;
    private Integer age;
    private String phone;
    private String avatar;
    private String specialty;
    private String intro;
    private String level;
    private BigDecimal price;
    private Integer status;
    private LocalDateTime createTime;
}
