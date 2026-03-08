package com.nxlgcx;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.nxlgcx.**.mapper")
public class NxlgcxApplication {

    public static void main(String[] args) {
        SpringApplication.run(NxlgcxApplication.class, args);
    }
}
