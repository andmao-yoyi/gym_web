package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.BizException;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.Cart;
import com.gym.entity.Order;
import com.gym.entity.OrderItem;
import com.gym.entity.Product;
import com.gym.mapper.CartMapper;
import com.gym.mapper.OrderItemMapper;
import com.gym.mapper.OrderMapper;
import com.gym.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/order")
public class OrderController {

    private static final List<String> ALL_STATUS =
            Arrays.asList("待付款", "已付款", "已发货", "已完成", "已取消");

    @Autowired private OrderMapper orderMapper;
    @Autowired private OrderItemMapper itemMapper;
    @Autowired private CartMapper cartMapper;
    @Autowired private ProductMapper productMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String userName,
                     @RequestParam(required = false) String status,
                     @RequestParam(required = false) String orderNo,
                     @RequestParam(required = false) String startTime,
                     @RequestParam(required = false) String endTime) {
        if (status != null && !status.isEmpty() && !ALL_STATUS.contains(status)) {
            throw new BizException(400, "无效状态");
        }
        QueryWrapper<Order> w = buildQuery(userName, status, orderNo, startTime, endTime);
        return R.ok(orderMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @GetMapping("/{id}")
    public R<?> detail(@PathVariable Long id) {
        Order o = orderMapper.selectById(id);
        if (o == null) throw new BizException(404, "订单不存在");
        ensureViewable(o);
        List<OrderItem> items = itemMapper.selectList(new QueryWrapper<OrderItem>().eq("order_id", id));
        Map<String, Object> map = new HashMap<>();
        map.put("order", o);
        map.put("items", items);
        return R.ok(map);
    }

    @Transactional
    @PostMapping
    public R<?> create(@Valid @RequestBody Order o) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        List<Cart> carts = cartMapper.selectList(new QueryWrapper<Cart>().eq("user_id", lu.getId()));
        if (carts == null || carts.isEmpty()) throw new BizException(409, "购物车为空");

        BigDecimal total = BigDecimal.ZERO;
        for (Cart c : carts) {
            Product p = productMapper.selectById(c.getProductId());
            if (p == null) throw new BizException(409, "商品已下架: " + c.getProductName());
            int stock = p.getStock() == null ? 0 : p.getStock();
            if (stock < c.getQuantity())
                throw new BizException(409, "库存不足: " + p.getName() + " (剩余 " + stock + ")");
            total = total.add(c.getPrice().multiply(BigDecimal.valueOf(c.getQuantity())));
        }
        o.setOrderNo("O" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4));
        o.setUserId(lu.getId());
        o.setUserName(lu.getUsername());
        o.setTotalPrice(total);
        o.setStatus("待付款");
        orderMapper.insert(o);

        for (Cart c : carts) {
            OrderItem item = new OrderItem();
            item.setOrderId(o.getId());
            item.setOrderNo(o.getOrderNo());
            item.setProductId(c.getProductId());
            item.setProductName(c.getProductName());
            item.setCover(c.getCover());
            item.setPrice(c.getPrice());
            item.setQuantity(c.getQuantity());
            item.setSubtotal(c.getPrice().multiply(BigDecimal.valueOf(c.getQuantity())));
            itemMapper.insert(item);

            Product p = productMapper.selectById(c.getProductId());
            if (p != null) {
                p.setStock(Math.max(0, (p.getStock() == null ? 0 : p.getStock()) - c.getQuantity()));
                p.setSales((p.getSales() == null ? 0 : p.getSales()) + c.getQuantity());
                productMapper.updateById(p);
            }
        }
        cartMapper.delete(new QueryWrapper<Cart>().eq("user_id", lu.getId()));
        return R.ok(o);
    }

    @PutMapping("/pay/{id}")
    public R<?> pay(@PathVariable Long id) { return transition(id, "待付款", "已付款"); }

    @PutMapping("/ship/{id}")
    public R<?> ship(@PathVariable Long id) { return transition(id, "已付款", "已发货"); }

    @PutMapping("/complete/{id}")
    public R<?> complete(@PathVariable Long id) { return transition(id, "已发货", "已完成"); }

    @PutMapping("/cancel/{id}")
    public R<?> cancel(@PathVariable Long id) {
        Order o = loadOrThrow(id);
        ensureOwner(o);
        if ("已完成".equals(o.getStatus()) || "已取消".equals(o.getStatus())) {
            throw new BizException(409, "订单已处于终态: " + o.getStatus());
        }
        o.setStatus("已取消");
        orderMapper.updateById(o);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        Order o = loadOrThrow(id);
        ensureOwner(o);
        orderMapper.deleteById(id);
        itemMapper.delete(new QueryWrapper<OrderItem>().eq("order_id", id));
        return R.ok();
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) String userName,
                                         @RequestParam(required = false) String status,
                                         @RequestParam(required = false) String orderNo,
                                         @RequestParam(required = false) String startTime,
                                         @RequestParam(required = false) String endTime) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        if (status != null && !status.isEmpty() && !ALL_STATUS.contains(status)) {
            throw new BizException(400, "无效状态");
        }
        QueryWrapper<Order> w = buildQuery(userName, status, orderNo, startTime, endTime);
        List<Order> list = orderMapper.selectList(w);

        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append("订单号,用户,收货人,手机,地址,金额,状态,下单时间,备注\n");
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (Order o : list) {
            sb.append(csv(o.getOrderNo())).append(',')
              .append(csv(o.getUserName())).append(',')
              .append(csv(o.getReceiver())).append(',')
              .append(csv(o.getPhone())).append(',')
              .append(csv(o.getAddress())).append(',')
              .append(o.getTotalPrice() == null ? "" : o.getTotalPrice().toPlainString()).append(',')
              .append(csv(o.getStatus())).append(',')
              .append(o.getCreateTime() == null ? "" : o.getCreateTime().format(df)).append(',')
              .append(csv(o.getRemark())).append('\n');
        }
        byte[] body = sb.toString().getBytes(Charset.forName("UTF-8"));
        String fn = "orders-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv";
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.parseMediaType("text/csv;charset=UTF-8"));
        h.setContentDispositionFormData("attachment", fn);
        h.setContentLength(body.length);
        return ResponseEntity.ok().headers(h).body(body);
    }

    private QueryWrapper<Order> buildQuery(String userName, String status, String orderNo,
                                           String startTime, String endTime) {
        QueryWrapper<Order> w = new QueryWrapper<>();
        if (userName != null && !userName.isEmpty()) w.like("user_name", userName);
        if (status != null && !status.isEmpty()) w.eq("status", status);
        if (orderNo != null && !orderNo.isEmpty()) w.like("order_no", orderNo);
        if (startTime != null && !startTime.isEmpty()) w.ge("create_time", startTime);
        if (endTime != null && !endTime.isEmpty()) w.le("create_time", endTime);
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu != null && "user".equals(lu.getRole())) w.eq("user_id", lu.getId());
        w.orderByDesc("id");
        return w;
    }

    private Order loadOrThrow(Long id) {
        Order o = orderMapper.selectById(id);
        if (o == null) throw new BizException(404, "订单不存在");
        return o;
    }

    private R<?> transition(Long id, String from, String to) {
        Order o = loadOrThrow(id);
        ensureOwner(o);
        if (!from.equals(o.getStatus())) {
            throw new BizException(409, "当前状态 '" + o.getStatus() + "' 不允许操作");
        }
        o.setStatus(to);
        orderMapper.updateById(o);
        return R.ok();
    }

    private void ensureOwner(Order o) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        if ("user".equals(lu.getRole()) && !Objects.equals(o.getUserId(), lu.getId())) {
            throw new BizException(403, "无权操作他人订单");
        }
    }

    private void ensureViewable(Order o) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu != null && "user".equals(lu.getRole()) && !Objects.equals(o.getUserId(), lu.getId())) {
            throw new BizException(403, "无权查看该订单");
        }
    }

    private String csv(String s) {
        if (s == null) return "";
        boolean q = s.indexOf(',') >= 0 || s.indexOf('"') >= 0 || s.indexOf('\n') >= 0;
        String v = s.replace("\"", "\"\"");
        return q ? "\"" + v + "\"" : v;
    }
}
