package com.hongchu;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("dev")
@Slf4j
public class DatasourceIntegrationTest {

    @Autowired(required = false)
    private DataSource dataSource;

    @Test
    void testConnection() throws SQLException {
        assertNotNull(dataSource, "数据源未被创建");
        try (Connection conn = dataSource.getConnection()) {
            assertFalse(conn.isClosed(), "连接应处于开启状态");
            log.info("连接测试成功，连接池实现: {}", dataSource.getClass().getName());
        }
    }
}