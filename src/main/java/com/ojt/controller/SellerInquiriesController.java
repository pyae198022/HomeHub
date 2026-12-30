package com.ojt.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/seller/inquiries")
public class SellerInquiriesController {
    @GetMapping
    public String inquirie(Model model){
        return "seller/inquirie";
    }
}
