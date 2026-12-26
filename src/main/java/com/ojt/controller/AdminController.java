package com.ojt.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.ojt.services.GetCountService;


@Controller
public class AdminController {
    private final GetCountService getCountService;

    public AdminController(GetCountService getCountService) {
        this.getCountService = getCountService;
    }

    @GetMapping("/admin/dashboard")
    public String admindashboard(Model model) {
        model.addAttribute("userCount", getCountService.getUserCount());
        model.addAttribute("propertyCount", getCountService.getUserCount());
        model.addAttribute("userHistoryCount", getCountService.getUserCount());
        model.addAttribute("propertyReportCount", getCountService.getUserCount());
        return "admin/dashboard";
    }

    @GetMapping("/admin/properties")
    public String properties() {
        return "admin/propertyList";
    }

    @GetMapping("/admin/properties/detail")
    public String propertyReview() {
        return "admin/propertyDetail";
    }

    @GetMapping("/admin/reports/properties")
    public String reports() {
        return "admin/reportProperty";
    }

    @GetMapping("/admin/users")
    public String users() {
        return "admin/userList";
    }
    
}
