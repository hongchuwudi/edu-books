package com.hongchu.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hongchu.dto.OrderPlaceDTO;
import com.hongchu.dto.OrderQueryDTO;
import com.hongchu.entity.Book;
import com.hongchu.entity.Order;
import com.hongchu.exception.BaseException;
import com.hongchu.mapper.BookMapper;
import com.hongchu.mapper.OrderMapper;
import com.hongchu.result.PageResult;
import com.hongchu.service.OrderService;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private BookMapper bookMapper; // 用于检查教材库存等

    /**
     * 下单操作
     * @param orderPlaceDTO 下单DTO
     */
    @Override
    @Transactional
    public void placeOrder(OrderPlaceDTO orderPlaceDTO) {
        // 检查教材是否存在
        Book book = bookMapper.getById(orderPlaceDTO.getBookId());
        if (book == null)
            throw new BaseException("教材不存在");
        
        // 创建订单实体
        Order order = Order.builder()
                .orderQuantity(orderPlaceDTO.getOrderQuantity())
                .orderDate(new Date())
                .bookId(orderPlaceDTO.getBookId())
                .orderUserId(orderPlaceDTO.getOrderUserId())
                .orderType(orderPlaceDTO.getOrderType())
                .status(1) // 1-已下单
                .build();
        
        // 保存订单
        orderMapper.add(order);

    }

    /**
     * 取消订单
     * @param orderId 订单ID
     */
    @Override
    @Transactional
    public void cancelOrder(Long orderId) {
        // 获取订单
        Order order = orderMapper.getById(orderId);
        if (order == null)
            throw new BaseException("订单不存在");
        
        // 检查订单状态是否为已下单
        if (order.getStatus() != 1)
            throw new BaseException("只有已下单的订单才能取消");

        // 更新订单状态为已取消
        orderMapper.updateStatus(orderId, 3);

    }

    /**
     * 完成订单
     * @param orderId 订单ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeOrder(Long orderId) {
        // 获取订单
        Order order = orderMapper.getById(orderId);
        if (order == null)
            throw new BaseException("订单不存在");

        // 检查订单状态是否为已下单
        if (order.getStatus() != 1)
            throw new BaseException("只有已下单的订单才能完成");

        // 更新订单状态为已完成
        orderMapper.updateStatus(orderId, 2);
    }

    @Override
    public PageResult<Order> queryOrders(OrderQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        // 如果需要排序
        if (StringUtils.isNotBlank(queryDTO.getOrderBy()))
            PageHelper.orderBy(queryDTO.getOrderBy());

        List<Order> orders = orderMapper.listOrders(queryDTO);
        PageInfo<Order> pageInfo = new PageInfo<>(orders);

        return new PageResult<>(pageInfo.getTotal(), orders);
    }

    @Override
    public Order getOrderById(Long id) {
        return orderMapper.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOrder(Order order) {
        // 设置默认状态为已下单
        order.setStatus(1);
        orderMapper.insert(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrder(Order order) {
        orderMapper.update(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long id) {
        orderMapper.deleteById(id);
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        OrderQueryDTO queryDTO = new OrderQueryDTO();
        queryDTO.setPageSize(Integer.MAX_VALUE);
        queryDTO.setOrderUserId(userId);
        return orderMapper.listOrders(queryDTO);
    }
}