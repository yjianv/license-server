package com.clovsoft.license.web.admin.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.clovsoft.license.domain.Customer;
import com.clovsoft.license.domain.License;
import com.clovsoft.license.domain.Product;
import com.clovsoft.license.domain.User;
import com.clovsoft.license.helper.page.PageHelper;
import com.clovsoft.license.helper.page.PageInfo;
import com.clovsoft.license.mapper.CustomerMapper;
import com.clovsoft.license.mapper.LicenseMapper;
import com.clovsoft.license.mapper.ProductMapper;
import com.clovsoft.license.mapper.UserMapper;
import com.clovsoft.license.service.QRCodeService;
import com.clovsoft.license.shiro.ShiroHelper;
import com.clovsoft.license.util.DataTableResponse;
import com.clovsoft.license.util.JsonResult;
import com.clovsoft.license.util.SerialNumberUtils;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.ContextLoader;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

/**
 * Created by Jesse on 2014/10/11.
 */
@Slf4j
@RequestMapping("/admin")
@Controller("AdminLicenseController")
public class LicenseController {
    private static final Logger logger = LoggerFactory.getLogger(LicenseController.class);

    @Autowired
    private LicenseMapper licenseMapper;
    @Autowired
    private CustomerMapper customerMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private QRCodeService qrCodeService;

    @RequestMapping(value = "/license", method = RequestMethod.GET)
    public String list(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        return "admin/license/list";
    }

    @RequestMapping(value = "/license", method = RequestMethod.POST)
    public String search(Model model, Long customer) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        return "admin/license/list";
    }

    @ResponseBody
    @RequestMapping(value = "/license/get-licenses.json", method = RequestMethod.GET)
    public DataTableResponse getLicenses(@RequestParam(required = false) String serialNumber,
                                         @RequestParam(required = false) String customerName,
                                         @RequestParam(required = false) String productName,
                                         @RequestParam(required = false) Date beginCreateDate,
                                         @RequestParam(required = false) Date endCreateDate,
                                         @RequestParam(required = false) String decryptRequest,
                                         @RequestParam(required = false, defaultValue = "0") int start,
                                         @RequestParam(required = false, defaultValue = "25") int length,
                                         @RequestParam(required = false, defaultValue = "1") int draw) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return new DataTableResponse(0, 0, draw, null);
        }
        PageHelper.startPage((start / length) + 1, length);
        List<License> licenses = licenseMapper.getLicenseList(productName, customerName, serialNumber,
                beginCreateDate, new DateTime(endCreateDate).plusDays(1).toDate(), decryptRequest);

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

    @RequestMapping(value = "/license/generate", method = RequestMethod.GET)
    public String showGenerate(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        License license = new License();
        license.setSerialNumber(SerialNumberUtils.generateSerialNumber(12));
        license.setTrial(0);
        model.addAttribute("license", license);

        List<Customer> customers = customerMapper.getCustomers();
        model.addAttribute("customers", customers);

        List<User> users = userMapper.listUsers(6);
        model.addAttribute("users", users);

        List<Product> products = productMapper.getProducts();
        model.addAttribute("products", products);

        return "admin/license/generate";
    }

    @RequestMapping(value = "/license/generate", method = RequestMethod.POST)
    public String generate(@ModelAttribute("license") License license, Model model, BindingResult bindingResult) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        License license1 = licenseMapper.getLicenseBySerialNumber(license.getSerialNumber());
        if (license1 != null) {
            model.addAttribute("license", license);

            List<Customer> customers = customerMapper.getCustomers();
            model.addAttribute("customers", customers);

            List<User> users = userMapper.listUsers(6);
            model.addAttribute("users", users);

            List<Product> products = productMapper.getProducts();
            model.addAttribute("products", products);
            return "admin/license/generate";
        }
        license.setCreatedOn(new Date());
        license.setRegistered(false);
        license.setDeleted(false);
        licenseMapper.insertSelective(license);

        return "redirect:/admin/license";
    }

    @RequestMapping(value = "/license/batch-generate", method = RequestMethod.GET)
    public String showBatchGenerate(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        License license = new License();
        license.setTrial(0);
        model.addAttribute("license", license);

        List<Customer> customers = customerMapper.getCustomers();
        model.addAttribute("customers", customers);

        List<User> users = userMapper.listUsers(6);
        model.addAttribute("users", users);

        List<Product> products = productMapper.getProducts();
        model.addAttribute("products", products);

        return "admin/license/batch-generate";
    }

    @RequestMapping(value = "/license/batch-generate", method = RequestMethod.POST)
    public String batchGenerate(@ModelAttribute("license") License license,
                                @RequestParam("batchNumber") Integer batchNumber,
                                Model model, BindingResult bindingResult) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        List<String> serialNumbers = new LinkedList<>();
        String beforSerialNumber = SerialNumberUtils.generateSerialNumber(9);
        for (int i = 0; i < batchNumber; i++) {
            if (batchNumber > 999) {
                break;
            }
            String serialNumber = beforSerialNumber + new DecimalFormat("000").format(i);
            License license1 = licenseMapper.getLicenseBySerialNumber(serialNumber);
            if (license1 != null) {
                batchNumber++;
                continue;
            }
            license.setSerialNumber(serialNumber);
            license.setCreatedOn(new Date());
            license.setRegistered(false);
            license.setDeleted(false);
            licenseMapper.insertSelective(license);
            serialNumbers.add(serialNumber);
        }

        // 生成Excel二维码文件
        String absFileName = "/static/file/" + java.util.UUID.randomUUID() + ".xls";
        String fileName = ContextLoader.getCurrentWebApplicationContext().getServletContext().getRealPath("/WEB-INF" + absFileName);
        qrCodeService.generateXsl(fileName, serialNumbers);

        model.addAttribute("serialNumbers", serialNumbers);
        model.addAttribute("qrFilePath", absFileName);
        return "admin/license/batch-generate-success";
    }

    @RequestMapping(value = "/license/batch-random-generate", method = RequestMethod.GET)
    public String showBatchRandomGenerate(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        License license = new License();
        license.setTrial(0);
        model.addAttribute("license", license);

        List<Customer> customers = customerMapper.getCustomers();
        model.addAttribute("customers", customers);

        List<User> users = userMapper.listUsers(6);
        model.addAttribute("users", users);

        List<Product> products = productMapper.getProducts();
        model.addAttribute("products", products);

        return "admin/license/batch-random-generate";
    }

    @RequestMapping(value = "/license/batch-random-generate", method = RequestMethod.POST)
    public String batchRandomGenerate(@ModelAttribute("license") License license,
                                      @RequestParam("batchNumber") Integer batchNumber,
                                      Model model, BindingResult bindingResult) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        List<String> serialNumbers = new LinkedList<>();
        for (int i = 0; i < batchNumber; i++) {
            String serialNumber = SerialNumberUtils.generateComplexSerialNumber(12);

            License license1 = licenseMapper.getLicenseBySerialNumber(serialNumber);
            if (license1 != null) {
                batchNumber++;
                continue;
            }
            license.setSerialNumber(serialNumber);
            license.setCreatedOn(new Date());
            license.setRegistered(false);
            license.setDeleted(false);
            licenseMapper.insertSelective(license);
            serialNumbers.add(serialNumber);
        }

        // 生成Excel二维码文件
        String absFileName = "/static/file/" + java.util.UUID.randomUUID() + ".xls";
        String fileName = ContextLoader.getCurrentWebApplicationContext().getServletContext().getRealPath("/WEB-INF" + absFileName);
        qrCodeService.generateXsl(fileName, serialNumbers);

        model.addAttribute("serialNumbers", serialNumbers);
        model.addAttribute("qrFilePath", absFileName);
        return "admin/license/batch-generate-success";
    }

    @RequestMapping(value = "/license/batch-random-number-generate", method = RequestMethod.GET)
    public String showBatchRandomNumberGenerate(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        License license = new License();
        license.setTrial(0);
        model.addAttribute("license", license);

        List<Customer> customers = customerMapper.getCustomers();
        model.addAttribute("customers", customers);

        List<User> users = userMapper.listUsers(6);
        model.addAttribute("users", users);

        List<Product> products = productMapper.getProducts();
        model.addAttribute("products", products);

        return "admin/license/batch-random-generate";
    }

    @RequestMapping(value = "/license/batch-random-number-generate", method = RequestMethod.POST)
    public String batchRandomNumberGenerate(@ModelAttribute("license") License license,
                                            @RequestParam("batchNumber") Integer batchNumber,
                                            Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        List<String> serialNumbers = new LinkedList<>();
        for (int i = 0; i < batchNumber; i++) {
            String serialNumber = SerialNumberUtils.generateSerialNumber(12);

            License license1 = licenseMapper.getLicenseBySerialNumber(serialNumber);
            if (license1 != null) {
                batchNumber++;
                continue;
            }
            license.setSerialNumber(serialNumber);
            license.setCreatedOn(new Date());
            license.setRegistered(false);
            license.setDeleted(false);
            licenseMapper.insertSelective(license);
            serialNumbers.add(serialNumber);
        }

        // 生成Excel二维码文件
        String absFileName = "/static/file/" + java.util.UUID.randomUUID() + ".xls";
        String fileName = ContextLoader.getCurrentWebApplicationContext().getServletContext().getRealPath("/WEB-INF" + absFileName);
        qrCodeService.generateXsl(fileName, serialNumbers);

        model.addAttribute("serialNumbers", serialNumbers);
        model.addAttribute("qrFilePath", absFileName);
        return "admin/license/batch-generate-success";
    }

    @RequestMapping(value = "/license/verify", method = RequestMethod.GET)
    public String showVerify(Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        return "admin/license/verify";
    }

    @RequestMapping(value = "/license/edit/{id:[0-9]+}", method = RequestMethod.GET)
    public String showEdit(@PathVariable Long id, Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        License license = licenseMapper.selectByPrimaryKey(id);
        model.addAttribute("license", license);

        List<Customer> customers = customerMapper.getCustomers();
        model.addAttribute("customers", customers);

        List<Product> products = productMapper.getProducts();
        model.addAttribute("products", products);

        return "admin/license/edit";
    }

    @RequestMapping(value = "/license/edit/{id}", method = RequestMethod.POST)
    public String edit(@PathVariable(value = "id") Long id, License license, Model model, BindingResult bindingResult) {
        System.out.println(license);
        if (!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        List<Customer> customers = customerMapper.getCustomers();
        model.addAttribute("customers", customers);

        List<Product> products = productMapper.getProducts();
        model.addAttribute("products", products);

        List<User> users = userMapper.listUsers(6);
        model.addAttribute("users", users);

        if (bindingResult.hasErrors()) {
            model.addAttribute("license", license);
            return "admin/license/edit";
        }

        License oldLicense = licenseMapper.selectByPrimaryKey(id);
        if (oldLicense == null || oldLicense.getRegistered() || oldLicense.getDeleted()) {
            return "redirect:/customer/";
        }

        License updateLicense = new License();
        updateLicense.setId(id);
        updateLicense.setProductId(license.getProductId());
        updateLicense.setCustomerId(license.getCustomerId());
        updateLicense.setTrial(license.getTrial());
        updateLicense.setInteger1(license.getInteger1());
        updateLicense.setInteger2(license.getInteger2());
        updateLicense.setInteger3(license.getInteger3());
        updateLicense.setString1(license.getString1());
        updateLicense.setString2(license.getString2());
        updateLicense.setString3(license.getString3());
        updateLicense.setActivateOn(license.getActivateOn());
        updateLicense.setRemark(license.getRemark());
        licenseMapper.updateByPrimaryKeySelective(updateLicense);

        license = licenseMapper.selectByPrimaryKey(id);
        model.addAttribute("license", license);

        return "admin/license/edit";
    }

    @ResponseBody
    @RequestMapping(value = "/license/delete/{id:[0-9]+}", method = RequestMethod.POST)
    public JsonResult delete(@PathVariable("id") Long id, Model model) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return new JsonResult(-1, "删除失败");
        }

        JsonResult result;
        try {
            License license = licenseMapper.getLicenseById(id);
            if (license != null) {
                if (license.getRegistered()) {
                    result = new JsonResult(-1, "删除失败：该注册码已注册");
                } else {
                    licenseMapper.deleteLicense(id);
                    result = new JsonResult(0, "删除成功");
                }
            } else {
                result = new JsonResult(-1, "删除失败：没找到要删除的记录");
            }
        } catch (Exception ex) {
            result = new JsonResult(-1, "删除失败");
        }

        return result;
    }

    @ResponseBody
    @RequestMapping(value = "/license/logoff/{id:[0-9]+}", method = RequestMethod.POST)
    public JsonResult logoff(@PathVariable("id") Long id, HttpServletRequest request) {
        if (!ShiroHelper.subjectHasRole("admin")) {
            return new JsonResult(-1, "注销失败");
        }

        JsonResult result;
        try {
            License license = licenseMapper.getLicenseById(id);
            if (license != null) {
                if (license.getRegistered()) {
                    license.setRequestCode(null);
                    license.setResponseCode(null);
                    license.setModifiedOn(new Date());
                    license.setRegistered(false);
                    license.setDecryptRequest(null);
                    license.setLastIp(request.getRemoteAddr());
                    licenseMapper.updateByPrimaryKeySelective(license);

                    result = new JsonResult(-1, "注销成功");
                } else {
                    result = new JsonResult(0, "注销失败：该注册号还没注册");
                }
            } else {
                result = new JsonResult(-1, "注销失败：没找到要注销的记录");
            }
        } catch (Exception ex) {
            result = new JsonResult(-1, "注销失败");
        }

        return result;
    }

    @RequestMapping(value = "/license/getqrcode/{serialNumber}", method = RequestMethod.GET)
    private void getQRCode(@PathVariable String serialNumber, HttpServletRequest request,
                           HttpServletResponse response) {
        BufferedImage bufferedImage = qrCodeService.toBufferedImage(serialNumber);
        try {
            OutputStream outputStream = response.getOutputStream();
            ImageIO.write(bufferedImage, "png", outputStream);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
