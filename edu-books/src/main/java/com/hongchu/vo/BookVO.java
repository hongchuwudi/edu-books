package com.hongchu.vo;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookVO {
    private Long id;
    private String isbn;            //  出版书号13或者10位

    private String bookName;        //  书名

    private Long pubId;             //  出版社id
    private String publisherName;   //  出版社名
    private String publisherContact;
    private String publisherPhone;

    private Long subject;
    private Long grade;

    private String subjectName;     //  科目名称
    private String gradeName;       //  年级名称

    private BigDecimal price;
    private Integer stock;          //  库存

    private String picture;
    private String littleComment;   //  简介

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}