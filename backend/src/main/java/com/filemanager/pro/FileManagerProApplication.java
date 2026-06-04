package com.filemanager.pro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class FileManagerProApplication {
    public static void main(String[] args) {
        SpringApplication.run(FileManagerProApplication.class, args);
    }
}

