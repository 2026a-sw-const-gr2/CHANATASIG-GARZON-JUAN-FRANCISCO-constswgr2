package com.animebook.catalogo.api_catalogo.controller.view;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class NavegacionController {
    @GetMapping("/")
    public String home() {
        return "index.html";
    }
    
}
