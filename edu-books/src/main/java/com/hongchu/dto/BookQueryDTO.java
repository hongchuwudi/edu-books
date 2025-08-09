package com.hongchu.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookQueryDTO {
    // 教材字段条件
    private String isbn;
    private String bookName;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer minStock;
    private Integer maxStock;
    
    // 出版社条件
    private String pubId;
    private String publisherName;
    private String publisherContact;
    private String publisherPhone;
    
    // 教材分类条件
    private Long subject;  // 教材类型id 1-9语数英地政史物化生
    private Long grade;    // 年级id 0学前教育 1-9 小学初中 10-12 高中
    
    // 分页参数
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    
    // 排序字段
    private String sortField = "create_time";
    private String sortOrder = "desc"; // asc/desc
    private Boolean isAll = false;
}