package com.ojt.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SellerController {
    @GetMapping("/seller/dashboard")
    public String dashboard() {
        return "seller/dashboard";
    }

    @GetMapping("/seller/properties/new")
    public String addProperty() {
        return "seller/addProperty";
    }

    @GetMapping("/seller/propert/list")
    public String properties() {
        return "seller/propertyList";
    }

    @GetMapping("/seller/inquiries")
    public String inquiries() {
        return "seller/inquirie";
    }

    @GetMapping("/seller/applications")
    public String applications() {
        return "seller/application";
    }

    @GetMapping("/seller/appoinment")
    public String appoinment() {
        return "seller/viewAppoinment";
    }
}
