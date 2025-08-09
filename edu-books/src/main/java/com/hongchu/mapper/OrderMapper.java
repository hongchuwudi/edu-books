package com.hongchu.mapper;

import com.hongchu.dto.OrderQueryDTO;
import com.hongchu.entity.Order;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderMapper {

    /**
     * 新增订单
     * @param order 订单实体
     */
    void add(Order order);

    /**
     * 根据ID获取订单
     * @param id 订单ID
     * @return 订单实体
     */
    Order getById(Long id);

    /**
     * 更新订单状态
     * @param id 订单ID
     * @param status 新状态
     */
    void updateStatus(@Param("id") Long id, @Param("status") int status);

    /**
     * 分页条件查询订单列表
     * @param queryDTO 查询条件
     * @return 订单列表
     */
    List<Order> listOrders(OrderQueryDTO queryDTO);

    /**
     * 新增订单
     * @param order 订单信息
     * @return 影响行数
     */
    @Insert("INSERT INTO orders(order_quantity, order_date, book_id, order_user_id, order_type, status) " +
            "VALUES(#{orderQuantity}, #{orderDate}, #{bookId}, #{orderUserId}, #{orderType}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    /**
     * 更新订单
     * @param order 订单信息
     * @return 影响行数
     */
    int update(Order order);

    /**
     * 根据ID删除订单
     * @param id 订单ID
     * @return 影响行数
     */
    @Delete("DELETE FROM orders WHERE id = #{id}")
    int deleteById(Long id);

    /**
     * 根据用户ID查询订单数量
     * @param userId 用户ID
     * @return 订单数量
     */
    @Select("SELECT COUNT(*) FROM orders WHERE order_user_id = #{userId}")
    int countByUserId(Long userId);
}