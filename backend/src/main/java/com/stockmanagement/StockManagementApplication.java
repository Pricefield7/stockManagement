package com.stockmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.stockmanagement.config.DatabaseInitializer;
@SpringBootApplication
public class StockManagementApplication {

    public static void main(String[] args) {

        SpringApplication application =
                new SpringApplication(StockManagementApplication.class);

        application.addInitializers(new DatabaseInitializer());

        application.run(args);
    }
}