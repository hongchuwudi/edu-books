package com.hongchu;


import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication
@Slf4j
public class EduBooksApplication {

    public static void main(String[] args) {
        SpringApplication.run(EduBooksApplication.class, args);
        log.info("------------服务器运行中------------");
    }

}
