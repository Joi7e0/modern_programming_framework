package ua.edu.traveler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TravelerWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelerWebApplication.class, args);
    }
}
