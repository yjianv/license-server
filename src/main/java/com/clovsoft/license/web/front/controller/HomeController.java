package com.clovsoft.license.web.front.controller;

import org.joda.time.DateTime;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Created by Jesse on 2014/10/25.
 */
@Controller
public class HomeController {

    @GetMapping(value = "/")
    public String index(Model model) {
        return "front/index";
    }

    @RequestMapping(value = {"/{login:login;?.*}"})
    public String login(Model model) {
        return "front/login";
    }

    @ResponseBody
    @RequestMapping(value = "/get-current-time")
    public String getCurrentTime() {
        return new DateTime().toString("yyyy-MM-dd HH:mm:ss");
    }

    @ResponseBody
    @RequestMapping(value = "/get-current-millis")
    public Long getCurrentMillis() {
        return new DateTime().getMillis();
    }

}
