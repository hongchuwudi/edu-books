package com.hongchu.controller.user;

import com.hongchu.context.BaseContext;
import com.hongchu.dto.OrderPlaceDTO;
import com.hongchu.entity.Order;
import com.hongchu.result.Result;
import com.hongchu.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("UserOrderController")
@RequestMapping("/user/order")
@Slf4j
@CrossOrigin
public class OrderController {
    @Autowired
    private OrderService orderService;

    // 下单操作
    @PostMapping("/place")
    public Result<Object> placeOrder(@RequestBody OrderPlaceDTO orderPlaceDTO) {
        log.info("下单请求: {}", orderPlaceDTO);
        orderService.placeOrder(orderPlaceDTO);
        return Result.success();
    }

    // 取消订单
    @PostMapping("/cancel/{orderId}")
    public Result<Object> cancelOrder(@PathVariable Long orderId) {
        log.info("取消订单请求, 订单ID: {}", orderId);
        orderService.cancelOrder(orderId);
        return Result.success();
    }

    // 完成订单
    @PostMapping("/complete/{orderId}")
    public Result<Object> completeOrder(@PathVariable Long orderId) {
        log.info("完成订单请求, 订单ID: {}", orderId);
        orderService.completeOrder(orderId);
        return Result.success();
    }

    //  查看订单
    @GetMapping("/my")
    public Result<List<Order>> getMyOrders() {
        Long userId = BaseContext.getCurrentId();
        return Result.success(orderService.getOrdersByUserId(userId));
    }
}
