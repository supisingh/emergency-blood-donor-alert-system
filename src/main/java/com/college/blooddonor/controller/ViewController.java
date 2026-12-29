package com.college.blooddonor.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/donors/new")
    public String donorForm() {
        return "register-donor";
    }

    @GetMapping("/requests/new")
    public String requestForm() {
        return "raise-request";
    }
}
