package com.clovsoft.license.web.admin.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.clovsoft.license.domain.Product;
import com.clovsoft.license.mapper.ProductMapper;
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
 * Created by Jesse on 2014/10/11.
 */
@RequestMapping("/admin")
@Controller("AdminProductController")
public class ProductController {
    Logger logger = LoggerFactory.getLogger(Runtime.class);

    @Autowired
    private ProductMapper productMapper;

    @RequestMapping(value = "/product", method = RequestMethod.GET)
    public String list(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        return "admin/product/list";
    }

    @ResponseBody
    @RequestMapping(value = "/product/get-products.json", method = RequestMethod.GET)
    public DataTableResponse getCustomers(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return new DataTableResponse(null);
        }

        List<Product> products = productMapper.getProducts();

        JSONArray productArray = new JSONArray();
        for (Product product : products) {
            JSONObject productJson = new JSONObject();
            productJson.put("id", product.getId());
            productJson.put("name", product.getName());
            productJson.put("code", product.getCode());
            productJson.put("orderNo", product.getOrderNo());
            productArray.add(productJson);
        }

        DataTableResponse response = new DataTableResponse(productArray);
        return response;
    }

    @RequestMapping(value = "/product/edit/{id:[0-9]+}", method = RequestMethod.GET)
    public String showEidt(Model model, @PathVariable Long id) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        Product product = productMapper.getProductById(id);
        if (product == null) {
            return "redirect:/admin/product/";
        }

        model.addAttribute("product", product);

        return "admin/product/edit";
    }

    @RequestMapping(value = "/product/update", method = RequestMethod.GET)
    public String showUpdate(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        return "admin/product/update";
    }

    @RequestMapping(value = "/product/create", method = RequestMethod.GET)
    public String showCreate(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        Product product = new Product();
        model.addAttribute("product", product);

        return "admin/product/create";
    }

    @RequestMapping(value = "/product/create", method = RequestMethod.POST)
    public String create(@ModelAttribute("product") Product product, Model model, BindingResult bindingResult) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("product", product);
            return "admin/product/create";
        }
        try {
            productMapper.insertProduct(product);
        } catch (Exception ex) {
            logger.error("添加产品失败", ex);
        }

        return "redirect:/admin/product";
    }

    @ResponseBody
    @RequestMapping(value = "/product/delete/{id:[0-9]+}", method = RequestMethod.POST)
    public JsonResult delete(@PathVariable Long id, Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return new JsonResult(0, "删除失败");
        }

        JsonResult result;
        try {
            productMapper.deleteProduct(id);
            result = new JsonResult(0, "删除成功");
        } catch (Exception ex) {
            logger.error("删除产品失败(" + id + ")", ex);
            result = new JsonResult(0, "删除失败");
        }
        return result;
    }
}
