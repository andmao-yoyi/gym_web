package com.gym.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("`order`")
public class Order {
    private Long id;
    private String orderNo;
    private Long userId;
    private String userName;
    private BigDecimal totalPrice;

    @NotBlank(message = "不能为空")
    @Size(max = 120, message = "长度不能超过 120")
    private String address;

    @NotBlank(message = "不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "格式不正确")
    private String phone;

    @NotBlank(message = "不能为空")
    @Size(max = 20, message = "长度不能超过 20")
    private String receiver;

    private String status;

    @Size(max = 200, message = "长度不能超过 200")
    private String remark;

    private LocalDateTime createTime;
}
