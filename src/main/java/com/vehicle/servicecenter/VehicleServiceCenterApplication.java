package com.vehicle.servicecenter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class VehicleServiceCenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(VehicleServiceCenterApplication.class, args);
    }
}
