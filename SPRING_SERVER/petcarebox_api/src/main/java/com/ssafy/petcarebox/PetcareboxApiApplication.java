package com.ssafy.petcarebox;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.ssafy.petcarebox.mapper")
public class PetcareboxApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetcareboxApiApplication.class, args);
    }
}
