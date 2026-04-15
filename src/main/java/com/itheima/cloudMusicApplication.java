package com.itheima;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class cloudMusicApplication
{
    public static void main(String[] args) {
        SpringApplication.run(cloudMusicApplication.class,args);
    }
}
