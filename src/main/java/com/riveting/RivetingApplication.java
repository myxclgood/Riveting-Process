package com.riveting;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 铆接工艺编辑与ITP质量计划控制系统 - 启动类
 *
 * @author Riveting System
 * @since 2024-01-01
 */
@SpringBootApplication
@MapperScan("com.riveting.mapper")
public class RivetingApplication {

    public static void main(String[] args) {
        SpringApplication.run(RivetingApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("铆接工艺编辑与ITP质量计划控制系统启动成功！");
        System.out.println("API文档地址: http://localhost:8080/doc.html");
        System.out.println("========================================\n");
    }
}
