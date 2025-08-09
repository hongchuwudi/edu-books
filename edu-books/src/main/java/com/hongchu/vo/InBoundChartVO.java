package com.hongchu.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InBoundChartVO {
    private List legendData;
    private List seriesData;
    private String title;
    private String subtitle;

}
