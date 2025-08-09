package com.hongchu;

import com.hongchu.utils.SnowflakeIdGeneratorUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class TestSnowflakeId {
    @Autowired
    private SnowflakeIdGeneratorUtil idGenerator;

    @Test
    public void getSnowId(){
        System.out.println(idGenerator.nextId());
        System.out.println(idGenerator.nextId());
        System.out.println(idGenerator.nextId());
        System.out.println(idGenerator.nextId());
    }
}
