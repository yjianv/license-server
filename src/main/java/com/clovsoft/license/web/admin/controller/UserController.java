package com.clovsoft.license.web.admin.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.clovsoft.license.domain.Customer;
import com.clovsoft.license.domain.User;
import com.clovsoft.license.mapper.CustomerMapper;
import com.clovsoft.license.mapper.UserMapper;
import com.clovsoft.license.shiro.ShiroHelper;
import com.clovsoft.license.util.DataTableResponse;
import com.clovsoft.license.util.JsonResult;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Created by Jesse on 2014/10/9.
 */
@RequestMapping("/admin")
@Controller("AdminUserController")
public class UserController {
    private Logger logger = LoggerFactory.getLogger(Runtime.class);

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private CustomerMapper customerMapper;

    @ModelAttribute("customerList")
    public List<Customer> populateCustomerList() {
        return this.customerMapper.getCustomers();
    }

    @RequestMapping(value = "/user", method = RequestMethod.GET)
    public String index(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/user/";
        }

        return "admin/user/list";
    }

    @ResponseBody
    @RequestMapping(value = "/user/get-users.json", method = RequestMethod.GET)
    public DataTableResponse getUsers(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return new DataTableResponse(null);
        }

        List<User> userList = userMapper.listUsers(null);

        JSONArray userArray = new JSONArray();
        for (User user : userList) {
            JSONObject userJson = new JSONObject();
            userJson.put("id", user.getId());
            userJson.put("userName", user.getUserName());
            userJson.put("customerName", user.getCustomerName());
            userJson.put("createdOn", new DateTime(user.getCreatedOn()).toString("yyyy-MM-dd HH:mm:ss"));
            userArray.add(userJson);
        }

        DataTableResponse response = new DataTableResponse(userArray);
        return response;
    }

    @RequestMapping(value = "/user/edit/{id:[0-9]+}", method = RequestMethod.GET)
    public String showEdit(Model model, @PathVariable Integer id) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/user/";
        }

        List<Customer> customerList = customerMapper.getCustomers();
        model.addAttribute("customerList", customerList);

        User user = userMapper.selectByPrimaryKey(id);
        if (user == null) {
            return "redirect:/admin/user/";
        }

        model.addAttribute("user", user);

        return "admin/user/edit";
    }

    @RequestMapping(value = "/user/create", method = RequestMethod.GET)
    public String showCreate(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/user/";
        }

        List<Customer> customerList = customerMapper.getCustomers();
        model.addAttribute("customerList", customerList);

        User user = new User();
        model.addAttribute("user", user);

        return "admin/user/create";
    }

    @RequestMapping(value = "/user/create", method = RequestMethod.POST)
    public String create(@ModelAttribute("user") User user, Model model, BindingResult bindingResult) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/user/";
        }

        try {
            user.setDeleted(false);
            userMapper.insertSelective(user);
        } catch (Exception ex) {
            logger.error("添加用户失败", ex);
        }

        return "redirect:/admin/user";
    }

    @ResponseBody
    @RequestMapping(value = "/user/delete/{id:[0-9]+}", method = RequestMethod.POST)
    public JsonResult delete(@PathVariable Integer id, Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return new JsonResult(0, "删除失败");
        }

        JsonResult result;
        try {
            User user = userMapper.selectByPrimaryKey(id);
            if (user != null && "admin".equals(user.getUserName())) {
                return new JsonResult(0, "删除失败，管理员帐号不能删除");
            }

            User updateUser = new User();
            updateUser.setId(id);
            updateUser.setDeleted(true);
            userMapper.updateByPrimaryKeySelective(user);
            result = new JsonResult(0, "删除成功");
        } catch (Exception ex) {
            logger.error("删除客户失败(" + id + ")", ex);
            result = new JsonResult(0, "删除失败");
        }
        return result;
    }

}
