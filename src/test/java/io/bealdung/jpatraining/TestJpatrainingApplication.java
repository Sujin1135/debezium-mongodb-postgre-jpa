package io.bealdung.jpatraining;

import org.springframework.boot.SpringApplication;

public class TestJpatrainingApplication {

    public static void main(String[] args) {
        SpringApplication.from(JpatrainingApplication::main).with(TestcontainersConfiguration.class)
            .run(args);
    }

}
