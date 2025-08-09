package com.hongchu.controller.admin;

import com.hongchu.dto.OrderQueryDTO;
import com.hongchu.entity.Order;
import com.hongchu.result.PageResult;
import com.hongchu.result.Result;
import com.hongchu.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("AdminOrderController")
@RequestMapping("/admin/order")
@Slf4j
@CrossOrigin
public class OrderController {
    @Autowired
    private OrderService orderService;

    @GetMapping("/list")
    public Result<PageResult<Order>> queryOrders(OrderQueryDTO queryDTO) {
        log.info("分页查询订单列表，参数：{}", queryDTO);
        return Result.success(orderService.queryOrders(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<Order> getOrderById(@PathVariable Long id) {
        return Result.success(orderService.getOrderById(id));
    }

    @PostMapping
    public Result<Void> addOrder(@RequestBody Order order) {
        orderService.addOrder(order);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateOrder(@RequestBody Order order) {
        orderService.updateOrder(order);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return Result.success();
    }

//    @GetMapping("/cancel")
//    public Result<>
}
