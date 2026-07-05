package com.xdy.houduan;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@MapperScan("com.xdy.houduan.mapper")
@EnableCaching
public class HouduanApplication {

    public static void main(String[] args) {
        SpringApplication.run(HouduanApplication.class, args);
    }

}
