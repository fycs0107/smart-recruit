package com.fycs.smartrecruit;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.fycs.smartrecruit.mapper") // 把它老老实实加回来
public class SmartRecruitApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartRecruitApplication.class, args);
    }
}