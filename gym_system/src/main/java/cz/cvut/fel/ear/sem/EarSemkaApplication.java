package cz.cvut.fel.ear.sem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "cz.cvut.fel.ear.sem")
public class EarSemkaApplication {
    public static void main(String[] args) {
        SpringApplication.run(EarSemkaApplication.class, args);
    }
}