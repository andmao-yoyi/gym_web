package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.BizException;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.Equipment;
import com.gym.entity.EquipmentRental;
import com.gym.mapper.EquipmentMapper;
import com.gym.mapper.EquipmentRentalMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/rental")
public class EquipmentRentalController {

    @Autowired private EquipmentRentalMapper rentalMapper;
    @Autowired private EquipmentMapper equipmentMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String userName,
                     @RequestParam(required = false) String status) {
        QueryWrapper<EquipmentRental> w = new QueryWrapper<>();
        if (userName != null && !userName.isEmpty()) w.like("user_name", userName);
        if (status != null && !status.isEmpty()) w.eq("status", status);
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu != null && "user".equals(lu.getRole())) w.eq("user_id", lu.getId());
        w.orderByDesc("id");
        return R.ok(rentalMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @PostMapping
    public R<?> apply(@RequestBody EquipmentRental r) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        Equipment eq = equipmentMapper.selectById(r.getEquipmentId());
        if (eq == null) throw new BizException("器材不存在");
        if (eq.getStock() == null || eq.getStock() <= 0) throw new BizException("库存不足");
        r.setUserId(lu.getId());
        r.setUserName(lu.getUsername());
        r.setEquipmentName(eq.getName());
        if (r.getStartDate() == null) r.setStartDate(LocalDate.now());
        if (r.getDays() == null || r.getDays() <= 0) r.setDays(1);
        r.setEndDate(r.getStartDate().plusDays(r.getDays()));
        r.setTotalPrice(eq.getRentPrice().multiply(BigDecimal.valueOf(r.getDays())));
        r.setStatus("待审核");
        rentalMapper.insert(r);
        return R.ok();
    }

    @PutMapping("/audit")
    public R<?> audit(@RequestBody EquipmentRental r) {
        EquipmentRental db = rentalMapper.selectById(r.getId());
        if (db == null) throw new BizException("记录不存在");
        db.setStatus(r.getStatus());
        db.setRemark(r.getRemark());
        rentalMapper.updateById(db);
        if ("已通过".equals(r.getStatus())) {
            Equipment eq = equipmentMapper.selectById(db.getEquipmentId());
            if (eq != null && eq.getStock() != null && eq.getStock() > 0) {
                eq.setStock(eq.getStock() - 1);
                equipmentMapper.updateById(eq);
            }
        }
        return R.ok();
    }

    @PutMapping("/return/{id}")
    public R<?> returnRental(@PathVariable Long id) {
        EquipmentRental db = rentalMapper.selectById(id);
        if (db == null) throw new BizException("记录不存在");
        db.setStatus("已归还");
        rentalMapper.updateById(db);
        Equipment eq = equipmentMapper.selectById(db.getEquipmentId());
        if (eq != null) {
            eq.setStock((eq.getStock() == null ? 0 : eq.getStock()) + 1);
            equipmentMapper.updateById(eq);
        }
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) { rentalMapper.deleteById(id); return R.ok(); }
}
