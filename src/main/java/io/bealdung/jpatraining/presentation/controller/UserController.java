package io.bealdung.jpatraining.presentation.controller;

import io.bealdung.jpatraining.infrastructure.entity.User;
import io.bealdung.jpatraining.infrastructure.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@AllArgsConstructor
public class UserController {
    private final UserRepository userRepository;

    @GetMapping("/greeting")
    public String greeting() {
        userRepository.save(new User("sattlub123@gmail.com", "최민규", "유수진", "google"));
        userRepository.findAll().forEach(System.out::println);
        return "Hello World!";
    }
}
