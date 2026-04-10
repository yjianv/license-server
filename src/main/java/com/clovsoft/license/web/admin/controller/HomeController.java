package com.clovsoft.license.web.admin.controller;

import com.alibaba.fastjson.JSONArray;
import com.clovsoft.license.domain.License;
import com.clovsoft.license.mapper.LicenseMapper;
import com.clovsoft.license.shiro.ShiroHelper;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Created by Jesse on 2014/10/27.
 */
@RequestMapping("/admin")
@Controller("AdminHomeController")
public class HomeController {
    @Autowired
    private LicenseMapper licenseMapper;

    @RequestMapping(value = {"/", "/dashboard"}, method = RequestMethod.GET)
    public String index(Model model) {
        if(!ShiroHelper.isLogin()) {
            return "redirect:/login";
        }
        if(!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        List<License> registeredLicenses = licenseMapper.getRegisteredLicensesTop20();
        model.addAttribute("registeredLicenses", registeredLicenses);

        JSONArray jsonLicenseStatisticals = new JSONArray();
        List<Map<String, Object>> licenseStatistical = licenseMapper.getLicenseStatisticalLast7Day();
        int i = 0;
        for (Map<String, Object> statistical : licenseStatistical) {
            JSONArray jsonArray = new JSONArray();
            jsonArray.add(i);
            //jsonArray.add(statistical.get("sdate"));
            jsonArray.add(statistical.get("scount"));
            jsonLicenseStatisticals.add(jsonArray);
            i++;
        }
        model.addAttribute("licenseStatistical", jsonLicenseStatisticals.toJSONString());

        return "admin/index";
    }

}
