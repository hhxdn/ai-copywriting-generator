package com.ai.copywriting;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.ai.copywriting.mapper")
@EnableScheduling
public class CopywritingApplication {
    public static void main(String[] args) {
        SpringApplication.run(CopywritingApplication.class, args);
    }
}
