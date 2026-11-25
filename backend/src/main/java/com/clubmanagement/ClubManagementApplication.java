package com.clubmanagement;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 广科大社团活动管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.clubmanagement.mapper")
public class ClubManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClubManagementApplication.class, args);
        System.out.println("=============================================");
        System.out.println("  广科大社团活动管理系统启动成功！");
        System.out.println("  后端地址: http://localhost:8080");
        System.out.println("=============================================");
    }
}
