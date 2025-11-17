package com.process;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@MapperScan("com.process.mapper")
@EnableTransactionManagement
public class ProcessManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProcessManagementApplication.class, args);
    }
}
