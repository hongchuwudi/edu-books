package com.hongchu.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 分页查询结果封装类
 * @param <T> 数据类型
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private long total;      // 总记录数
    private List<T> records; // 当前页数据集合

    /**
     * 成功返回分页结果
     * @param total 总记录数
     * @param records 当前页数据
     * @param <T> 数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> success(long total, List<T> records) {
        return new PageResult<>(total, records);
    }
}