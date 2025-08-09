package com.hongchu.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.extern.java.Log;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO {
    private Long id;
    private String isbn;
    private String bookName;
    private Long pubId;
    private Long typeId;
    private Long grade;
    private Long subject;
    private BigDecimal price;
    private Integer stock;
    private String picture;
    private String littleComment;
}