package com.hongchu.dto;

import lombok.Data;

@Data
public class PublisherQueryDTO {
    private Integer pageNum = 1;      // 当前页码，默认为1
    private Integer pageSize = 10;    // 每页数量，默认为10

    private String pubName;           // 出版社名称模糊查询
    private String contactName;       // 联系人姓名模糊查询
    private String phone;             // 电话精确查询
    private String address;           // 地址
}