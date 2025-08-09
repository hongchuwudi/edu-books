package com.hongchu;

import java.sql.Connection;
import java.sql.DriverManager;

public class TestJDBC {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/edu_books?serverTimezone=Asia/Shanghai";
        try (Connection conn = DriverManager.getConnection(url, "root", "hongchu")) {
            System.out.println("手动连接成功！");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
