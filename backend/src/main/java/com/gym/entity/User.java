package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("`user`")
public class User {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String realName;
    private String gender;
    private String phone;
    private String email;
    private String avatar;
    private BigDecimal balance;
    private Integer status;
    private LocalDateTime createTime;
}
