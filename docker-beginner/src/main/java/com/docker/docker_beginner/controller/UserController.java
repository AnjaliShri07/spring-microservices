package com.docker.docker_beginner.controller;

import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class UserController {

    @GetMapping("/users")
    public String getUser(
            @RequestParam
            @Pattern(regexp = "^[A-Za-z0-9_-]{1,64}$",
                    message = "userId must contain 1-64 letters, digits, underscores, or hyphens")
            String userId) {
        return userId;
    }

}
