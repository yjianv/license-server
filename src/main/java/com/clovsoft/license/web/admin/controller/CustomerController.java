package com.clovsoft.license.web.admin.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.clovsoft.license.domain.Customer;
import com.clovsoft.license.mapper.CustomerMapper;
import com.clovsoft.license.shiro.ShiroHelper;
import com.clovsoft.license.util.DataTableResponse;
import com.clovsoft.license.util.JsonResult;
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
@Controller("AdminCustomerController")
public class CustomerController {
    Logger logger = LoggerFactory.getLogger(Runtime.class);

    @Autowired
    private CustomerMapper customerMapper;

    @RequestMapping(value = "/customer", method = RequestMethod.GET)
    public String index(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        return "admin/customer/list";
    }

    @ResponseBody
    @RequestMapping(value = "/customer/get-customers.json", method = RequestMethod.GET)
    public DataTableResponse getCustomers(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return new DataTableResponse(null);
        }

        List<Customer> customers = customerMapper.getCustomers();

        JSONArray customerArray = new JSONArray();
        for (Customer customer : customers) {
            JSONObject customerJson = new JSONObject();
            customerJson.put("id", customer.getId());
            customerJson.put("name", customer.getName());
            customerJson.put("orderNo", customer.getOrderNo());
            customerArray.add(customerJson);
        }

        DataTableResponse response = new DataTableResponse(customerArray);
        return response;
    }


    @RequestMapping(value = "/customer/edit/{id:[0-9]+}", method = RequestMethod.GET)
    public String showEdit(Model model, @PathVariable Long id) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        Customer customer = customerMapper.getCustomerById(id);
        if (customer == null) {
            return "redirect:/admin/customer/";
        }

        model.addAttribute("customer", customer);

        return "admin/customer/edit";
    }

    @RequestMapping(value = "/customer/create", method = RequestMethod.GET)
    public String showCreate(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        Customer customer = new Customer();
        model.addAttribute("customer", customer);

        return "admin/customer/create";
    }

    @RequestMapping(value = "/customer/create", method = RequestMethod.POST)
    public String create(@ModelAttribute("customer") Customer customer, Model model, BindingResult bindingResult) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        try {
            customer.setDeleted(false);
            customerMapper.insertCustomer(customer);
        } catch (Exception ex) {
            logger.error("添加客户失败", ex);
        }

        return "redirect:/admin/customer";
    }

    @ResponseBody
    @RequestMapping(value = "/customer/delete/{id:[0-9]+}", method = RequestMethod.POST)
    public JsonResult delete(@PathVariable Long id, Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return new JsonResult(0, "删除失败");
        }

        JsonResult result;
        try {
            Customer customer = customerMapper.getCustomerById(id);
            if (customer != null && "admin".equals(customer.getName())) {
                return new JsonResult(0, "删除失败，管理员帐号不能删除");
            }

            customerMapper.deleteCustomer(id);
            result = new JsonResult(0, "删除成功");
        } catch (Exception ex) {
            logger.error("删除客户失败(" + id + ")", ex);
            result = new JsonResult(0, "删除失败");
        }
        return result;
    }

}
