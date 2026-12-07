package com.astroguide.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.TimeZone;

@SpringBootApplication
public class AstroguideApplication {

    public static void main(String[] args) {
        System.out.println(
                "JVM timezone: " + TimeZone.getDefault().getID()
        );

        SpringApplication.run(AstroguideApplication.class, args);
    }

}
