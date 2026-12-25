package com.ojt.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestParam;


@Controller
public class AdminController {
    @GetMapping("/admin/dashboard")
    public String admindashboard() {
        return "admin/dashboard";
    }
    
}
