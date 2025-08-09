package com.hongchu.dto;

import lombok.Data;

@Data
public class BookTypeQueryDTO {
    private Integer pageNum = 1;      // 当前页码，默认为1
    private Integer pageSize = 10;    // 每页数量，默认为10
    private Long id;
    private Integer subject;        //  科目id
    private Integer grade;          //  年级id
}
