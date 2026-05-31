package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gym.common.BizException;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.Cart;
import com.gym.entity.Product;
import com.gym.mapper.CartMapper;
import com.gym.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired private CartMapper cartMapper;
    @Autowired private ProductMapper productMapper;

    @GetMapping("/list")
    public R<?> list() {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        return R.ok(cartMapper.selectList(new QueryWrapper<Cart>().eq("user_id", lu.getId()).orderByDesc("id")));
    }

    @PostMapping
    public R<?> add(@RequestBody Cart c) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        Product p = productMapper.selectById(c.getProductId());
        if (p == null) throw new BizException("商品不存在");
        if (c.getQuantity() == null || c.getQuantity() <= 0) c.setQuantity(1);
        Cart exist = cartMapper.selectOne(new QueryWrapper<Cart>()
                .eq("user_id", lu.getId()).eq("product_id", c.getProductId()));
        if (exist != null) {
            exist.setQuantity(exist.getQuantity() + c.getQuantity());
            cartMapper.updateById(exist);
        } else {
            c.setUserId(lu.getId());
            c.setProductName(p.getName());
            c.setCover(p.getCover());
            c.setPrice(p.getPrice());
            cartMapper.insert(c);
        }
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody Cart c) {
        if (c.getQuantity() == null || c.getQuantity() <= 0) c.setQuantity(1);
        cartMapper.updateById(c);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) { cartMapper.deleteById(id); return R.ok(); }

    @DeleteMapping("/clear")
    public R<?> clear() {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        cartMapper.delete(new QueryWrapper<Cart>().eq("user_id", lu.getId()));
        return R.ok();
    }
}
