package com.food.delivery.user;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
/*
Класс создан для проверки работы сайта

localhost:8081/hello

 */
@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "User Service is running!";
    }
}
