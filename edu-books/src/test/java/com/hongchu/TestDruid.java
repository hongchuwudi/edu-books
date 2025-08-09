package com.hongchu;

import org.junit.jupiter.api.Test;

public class TestDruid {
    @Test
    void checkDruidClass() {
        try {
            Class.forName("com.alibaba.druid.pool.DruidDataSource");
            System.out.println("Druid 类加载成功");
        } catch (ClassNotFoundException e) {
            System.err.println("Druid 类未找到！");
        }
    }
}
