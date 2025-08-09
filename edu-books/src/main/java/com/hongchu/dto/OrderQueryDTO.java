package com.hongchu.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
public class OrderQueryDTO {
    // 分页参数
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    
    // 查询条件
    private Long bookId;
    private Long orderUserId;
    private Integer orderType; // 1-教师订购，2-学生订购
    private Integer status;    // 1-已下单,2-已完成,3-已取消
    private String bookName;
    private String userName;


    // 日期范围查询
    private LocalDateTime beginDate;
    private LocalDateTime endDate;
    
    // 可以添加排序字段
    private String orderBy = "order_date desc";
}