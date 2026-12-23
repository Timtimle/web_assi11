package vn.edu.hcmute.supportchat.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController_24110008 {
    @GetMapping("/support")
    public String support() {
        return "forward:/support.html";
    }
}
