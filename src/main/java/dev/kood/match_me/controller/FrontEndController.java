package dev.kood.match_me.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class FrontEndController {

    @RequestMapping("/{path:[^\\.]*}")
    public String redirect() {
        // Always return index.html for non-static paths
        return "forward:/index.html";
    }
}

