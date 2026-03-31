package com.bsc.autotrade;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AutoTradeApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutoTradeApplication.class, args);
    }

}
