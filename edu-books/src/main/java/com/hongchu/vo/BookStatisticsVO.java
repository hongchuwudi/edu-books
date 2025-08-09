package com.hongchu.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookStatisticsVO {
    private Long bookId;
    private String bookName;
    private String isbn;
    private Integer totalOrdered;
    private Integer totalInbound;
    private Integer totalIssued;
    private Integer currentStock;
}
