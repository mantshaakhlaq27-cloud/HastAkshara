package com.hastakshara;

import com.hastakshara.db.DatabaseManager;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MainApp {

    public static void main(String[] args) {
        DatabaseManager.getInstance().initialize();
        SpringApplication.run(MainApp.class, args);
    }
}
