package io.bealdung.jpatraining;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class JpatrainingApplication {

    public static void main(String[] args) {
        SpringApplication.run(JpatrainingApplication.class, args);
    }

}
