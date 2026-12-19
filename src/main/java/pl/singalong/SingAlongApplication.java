package pl.singalong;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import pl.singalong.config.ApplicationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ApplicationProperties.class)
public class SingAlongApplication {
    public static void main(String[] args) {
        SpringApplication.run(SingAlongApplication.class, args);
    }
}
