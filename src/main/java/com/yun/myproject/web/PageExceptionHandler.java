package com.yun.myproject.web;

import com.yun.myproject.common.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

// 화면 컨트롤러(web 패키지)에서 난 예외를 오류 화면으로 바꾼다
@ControllerAdvice(basePackages = "com.yun.myproject.web")
public class PageExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NotFoundException e, Model model) {
        model.addAttribute("status", 404);
        model.addAttribute("detail", e.getMessage());
        return "error"; // templates/error.html
    }
}
