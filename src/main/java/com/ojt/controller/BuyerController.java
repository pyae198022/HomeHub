package com.ojt.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class BuyerController {
    @GetMapping(value = "/buyer/dashboard", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public Resource dashboard() {
        return new ClassPathResource("templates/buyer/dashboard.htm");
    }

    @GetMapping("/buyer/activity")
    public String activity() {
        return "buyer/activity";
    }

    @GetMapping("/buyer/favorites")
    public String favorites() {
        return "buyer/buyerFavorites";
    }

    @GetMapping("/buyer/profile")
    public String profile() {
        return "buyer/buyerProfile";
    }
}
