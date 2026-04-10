package com.clovsoft.license.web.customer.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.clovsoft.license.domain.License;
import com.clovsoft.license.domain.User;
import com.clovsoft.license.helper.page.PageHelper;
import com.clovsoft.license.helper.page.PageInfo;
import com.clovsoft.license.mapper.LicenseMapper;
import com.clovsoft.license.mapper.LicenseSearch;
import com.clovsoft.license.mapper.UserMapper;
import com.clovsoft.license.service.QRCodeService;
import com.clovsoft.license.shiro.ShiroHelper;
import com.clovsoft.license.util.DataTableResponse;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Created by Jesse on 2015/6/6.
 */
@RequestMapping("/customer")
@Controller("CustomerLicenseController")
public class LicenseController {
    @Autowired
    private LicenseMapper licenseMapper;

    @Autowired
    private QRCodeService qrCodeService;

    @Autowired
    private UserMapper userMapper;


    @RequestMapping(value = "/", method = RequestMethod.GET)
    public String home(Model model) {
        if (!ShiroHelper.subjectHasRole("customer")) {
            return "redirect:/admin";
        }

        return "redirect:/customer/license";
    }

    @RequestMapping(value = "/license", method = RequestMethod.GET)
    public String list(Model model) {
        if (!ShiroHelper.isLogin()) {
            return "redirect:/login";
        }
        if (!ShiroHelper.subjectHasRole("customer")) {
            return "redirect:/admin";
        }

        return "customer/license/list";
    }

    @ResponseBody
    @RequestMapping(value = "/license/get-licenses.json", method = RequestMethod.GET)
    public DataTableResponse getLicenses(@RequestParam(required = false, defaultValue = "") String serialNumber,
                                         @RequestParam(required = false, defaultValue = "0") int start,
                                         @RequestParam(required = false, defaultValue = "25") int length,
                                         @RequestParam(required = false, defaultValue = "1") int draw, Model model) {
        if (!ShiroHelper.subjectHasRole("customer")) {
            return new DataTableResponse(null);
        }

        Subject subject = SecurityUtils.getSubject();
        String userName = subject.getPrincipal().toString();
        User user = userMapper.findByUserName(userName);
        if (user == null) {
            return new DataTableResponse(null);
        }

        // 内部用户才设置查询条件
        Integer userId = null;
        if (user.getCustomerId() == 6) {
            userId = user.getId();
        }

        PageHelper.startPage((start / length) + 1, length);
        List<License> licenses = licenseMapper.listLicenses(user.getCustomerId(), userId, serialNumber);
        PageInfo<License> page = new PageInfo(licenses);

        JSONArray licenseArray = new JSONArray();
        for (License license : licenses) {
            JSONObject licenseJson = new JSONObject();
            licenseJson.put("id", license.getId());
            licenseJson.put("customerName", license.getCustomerName());
            licenseJson.put("productName", license.getProductName());
            licenseJson.put("serialNumber", license.getSerialNumber());
            licenseJson.put("registered", license.getRegistered());
            licenseJson.put("trial", license.getTrial());
            if (license.getCreatedOn() != null) {
                licenseJson.put("createdOn", new DateTime(license.getCreatedOn()).toString("yyyy-MM-dd HH:mm:ss"));
            } else {
                licenseJson.put("createdOn", null);
            }
            if (license.getModifiedOn() != null) {
                licenseJson.put("modifiedOn", new DateTime(license.getModifiedOn()).toString("yyyy-MM-dd HH:mm:ss"));
            } else {
                licenseJson.put("modifiedOn", null);
            }
            if (license.getActivateOn() != null) {
                licenseJson.put("activateOn", new DateTime(license.getActivateOn()).toString("yyyy-MM-dd HH:mm:ss"));
            } else {
                licenseJson.put("activateOn", null);
            }
            licenseJson.put("remark", license.getRemark());

            licenseArray.add(licenseJson);
        }

        DataTableResponse response = new DataTableResponse(page.getTotal(), page.getTotal(), draw, licenseArray);
        return response;
    }

    @RequestMapping(value = "/license/getqrcode/{serialNumber}", method = RequestMethod.GET)
    private void getQRCode(@PathVariable String serialNumber, HttpServletRequest request, HttpServletResponse response) {
        BufferedImage bufferedImage = qrCodeService.toBufferedImage(serialNumber);
        try {
            OutputStream outputStream = response.getOutputStream();
            ImageIO.write(bufferedImage, "png", outputStream);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
