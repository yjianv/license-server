package com.clovsoft.license.web.customer.controller;

import com.clovsoft.license.domain.User;
import com.clovsoft.license.mapper.UserMapper;
import org.apache.shiro.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Created by Jesse on 2015/6/7.
 */
@RequestMapping("/account")
@Controller("CustomerAccountController")
public class AccountController {

    @Autowired
    private UserMapper userMapper;

    @RequestMapping(value = "/change-password", method = RequestMethod.GET)
    public String showChangePassword(Model model) {
//        org.apache.shiro.subject.Subject subject = SecurityUtils.getSubject();
//        if (subject != null && subject.getPrincipal() != null) {
//            Customer customer = customerMapper.getCustomerByName(subject.getPrincipal().toString());
//            if (customer != null)
//                model.addAttribute("customer", customer);
//        }

        return "customer/account/change-password";
    }

    @RequestMapping(value = "/change-password", method = RequestMethod.POST)
    public String changePassword(Model model,
                                 @RequestParam String oldPassword,
                                 @RequestParam String password,
                                 @RequestParam String repeatPassword) {
        System.out.println(oldPassword + " " + password + " " + repeatPassword);
        if (!password.equals(repeatPassword)) {
            model.addAttribute("error", "两次输入的密码不一致");
            return "customer/account/change-password";
        }

        org.apache.shiro.subject.Subject subject = SecurityUtils.getSubject();
        if (subject != null && subject.getPrincipal() != null) {
            User user = userMapper.findByUserName(subject.getPrincipal().toString());
            if (user != null) {
                if (oldPassword.equals(user.getPassword())) {
                    user.setPassword(password);
                    userMapper.updateByPrimaryKeySelective(user);
                    return "customer/account/change-succeed";
                }
            }
        }
        model.addAttribute("error", "修改密码失败");
        return "customer/account/change-password";
    }

}
