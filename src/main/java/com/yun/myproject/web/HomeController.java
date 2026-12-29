package com.yun.myproject.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // localhost:8080으로 들어오면 회원 목록으로 보낸다
    @GetMapping("/")
    public String home() {
        return "redirect:/web/members";
    }
}
