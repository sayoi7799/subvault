package com.subvault.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    /**
     * Forward client-side routes to index.html so React Router can handle them.
     * Excludes /api/** which is handled by MovieController.
     */
    @GetMapping(value = {
            "/",
            "/movie/**",
            "/tv/**"
    })
    public String forward() {
        return "forward:/index.html";
    }
}
