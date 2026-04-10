package com.clovsoft.license.web.front.controller;

import com.alibaba.fastjson.JSONObject;
import com.clovsoft.license.domain.*;
import com.clovsoft.license.helper.RSAHelper;
import com.clovsoft.license.mapper.LicenseMapper;
import com.clovsoft.license.mapper.PayOrderMapper;
import com.clovsoft.license.mapper.ProductMapper;
import com.clovsoft.license.service.YunBiaoService;
import com.clovsoft.license.util.JsonResult;
import com.clovsoft.license.util.SerialNumberUtils;
import com.clovsoft.license.web.front.model.RegisterModel;
import org.apache.commons.codec.binary.Base64;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created by Jesse on 2014/10/13.
 */
@Controller
public class LicenseController {
    private Logger logger = LoggerFactory.getLogger(Runtime.class);

    private static final String RESPONSE_PUBLIC_KEY =
            "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAtIKsot0pC78wyU+m6Lsk" + "\r" +
                    "EwJIbIp1znfaZVxUn85z4u/DXFERMjvyqa6Hgx2V71NjHn+a+pAy79rWJm8oDCgu" + "\r" +
                    "Nv4GZQQS8hEYZHgPF1WxLeApyT1i8o9LVAcfngizGNlWI54zQOsNbiOy5O+IX01S" + "\r" +
                    "m2vPF0JYGHoVsH9LqByFyo8eoNdwGQ9LjPHTziemP7rbcC0S64QThjLHbUwKe/Dw" + "\r" +
                    "7P1tfGQv83jRRY1AV4osnIDFaHY8BO1T/qh7JWxiVpbMudyRgjDqUOdGZExI3yIW" + "\r" +
                    "x5K+6mzVKbIcFDo8Pg48shT2eTvn5pByY0BfCbJ75dDY+xucWJpiBmR4cc26yDDa" + "\r" +
                    "PwIDAQAB" + "\r";

    private static final String RESPONSE_PRIVATE_KEY =
            "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQC0gqyi3SkLvzDJ" + "\r" +
                    "T6bouyQTAkhsinXOd9plXFSfznPi78NcUREyO/KproeDHZXvU2Mef5r6kDLv2tYm" + "\r" +
                    "bygMKC42/gZlBBLyERhkeA8XVbEt4CnJPWLyj0tUBx+eCLMY2VYjnjNA6w1uI7Lk" + "\r" +
                    "74hfTVKba88XQlgYehWwf0uoHIXKjx6g13AZD0uM8dPOJ6Y/uttwLRLrhBOGMsdt" + "\r" +
                    "TAp78PDs/W18ZC/zeNFFjUBXiiycgMVodjwE7VP+qHslbGJWlsy53JGCMOpQ50Zk" + "\r" +
                    "TEjfIhbHkr7qbNUpshwUOjw+DjyyFPZ5O+fmkHJjQF8Jsnvl0Nj7G5xYmmIGZHhx" + "\r" +
                    "zbrIMNo/AgMBAAECggEAAVX6OxZR6HFYxhSd0pkX8kAREySPLKD8b8WYJrqbZvGJ" + "\r" +
                    "S5SaAPoqmJDfFdxRML04PZCKMBKDHf1Lmms2K6jcdrG4kGTQUxRHTu8IhY6vyfwf" + "\r" +
                    "swqOQedHkm6fEEdWM/ffyFGyZWeX6NnAyCrxomrrEpVgqfZmun+ky3KVt7/GSbJ0" + "\r" +
                    "P9nc4zkSs7QoMRsIjmj3PVBQg9i/QdSkFIxJm/fGbZ9kSMfiTG6d0ZDiM+0JADVu" + "\r" +
                    "VKpgqZemjpaXdQtIa5NNalveAl/u3zWvEurd9aKwWzml2RnTb+8q0HBBcLGIloyN" + "\r" +
                    "mmGE1CUpyGjuivumSL19YuGQzJ+QTyR5ltXzAq7L8QKBgQDt7jKp7NpC3i5Buco7" + "\r" +
                    "DYG25ZkP72vp4kAxthjZcjT+5Wf/f5fFhCq8fR/26kVpGm6sXNfomjz2RC8zzSE0" + "\r" +
                    "kyOHmv4AfZrgKxbnWdxyaxyO2ogYP+/uPPQOy9+nmRIeZXGxBTEjEEkQvCg1Zycv" + "\r" +
                    "AKuecCS0mQD47lpQC3pFzgJFiQKBgQDCOCBs7FwiIvZMREdtme5gCgWWKmfPmoAX" + "\r" +
                    "dpwl0ZStM30yx2X5T64Dy8BHaoD5vxJXR2rz5Ps9Z4ZzWPVsppDVZfpY8I8MLwWI" + "\r" +
                    "bB4WlXX20RBrJzqjfQzVAyuq1ySc76oNiZ5zuk7PI9Bm6KUF9aCs4yNpfwMDYHeP" + "\r" +
                    "sP6Oge/3hwKBgAZ76VGMLN6Jo4UTBRna4mATnbo7chtrmQhByCeU3zDbG5xw47f0" + "\r" +
                    "RB3i4w4dkEqu97kmxpOGMIcdkJO+0VrXb65wYN+ujJvzUKp5XnKXzK1v8ymGBInf" + "\r" +
                    "i18j2zJ8D2xYo2KJm68y8GrOVeIur3iucf7dW4K4cLhX9oob5fclCBbRAoGAbmAx" + "\r" +
                    "ZVWqQqg16z/+i/YoN6JabG3rE1vNoggBU6jY4tnZNAuIE3jJ/1RDERMg+04wYTOw" + "\r" +
                    "P62JbusvyMvspnO+6dgLv5Hu6dCrR02Sh+km4j8MIqlntNPzf/dOUMf2Ac5eiVUF" + "\r" +
                    "nOVrtmK3JFTgvBNM3hQz4teQ4dFoAVxoPprvwm8CgYA+hAfxkYbjKyBFIe8UUsEt" + "\r" +
                    "DqnDzU9GJMeasMrB9b26XAQqn3J2vWu1NO4eyMQjuRg9y2Kn+al3s9+QZZydxeTX" + "\r" +
                    "Zy7l97MLUEcQrusrUxv6tYMQ+JNhvBIjPJin1YlT7/N/c5C8QxetHlO0YpRpKHqQ" + "\r" +
                    "bwM1WJKZ8yqkIFqRIbVuZw==" + "\r";

    private static final String REQUEST_PRIVATE_KEY =
            "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQDhO4ntOYnut3pR" + "\r" +
                    "Y2uaI0Q5QmQMW4vJX5Ke6PQBGbPQTrw971GGZYpXw1kb5Qxj00A5tYJe020gQCGB" + "\r" +
                    "CV9qwPUE+EP4dLd3mEyXnQzgOXihbr1B9D5Yo8bjGSVdQiSgGA4FIbg5xqaV43Wl" + "\r" +
                    "2arxyWIu+U6oKXbu+teDssBxN8YaOMAy+ZDgVrGG78/wnZ056O+YBQHsTPeGiKiX" + "\r" +
                    "pQqwKl1C5Wp1Hnil5FfojiNSUE7aB4eH8fAMYZPqw47Zvu9dTmcl/32PgbVJBthF" + "\r" +
                    "EVIQO0fdWrAiI/HYqzS+Y2vnBvlGjHENcV+owrqBe99PeUHiOIKxCqtCQ9LSV79M" + "\r" +
                    "yDvKcgA5AgMBAAECggEAbnTQc3JgXp3Ect2bC4B4GMyiXB0ZNKyWLzB3WYLNWD8E" + "\r" +
                    "uir/hDWP3vKCZNezd9FGEgcd5HszbTmGNM3v6V6vyrwmOVakExaxmTj/84a7zg+M" + "\r" +
                    "6Sdq2/WVuBHA7Tde1tR1K7cZrdvqHl/qdmeFGgZ1DCxfksCi/xgtUPz8u4lqsbhv" + "\r" +
                    "oE+xOI76KZpoSAtLRvhomP5IuXT1H3wPVBlmnoX9rhQzQ5O+JMnOA0Fj1kKOiqgh" + "\r" +
                    "ve5yQJjPsPW0hQccfJKKL4Rx9ng4nhpX8sPoVLTLN9UYOC2c6kkC8PGonLNpuyLM" + "\r" +
                    "9/EfkgYb1DKf9QQdz8xKHYAHNjyeh9tTKbhhhIn2AQKBgQDyxIOdd0pRpO7YdKbX" + "\r" +
                    "b3gKo/KZTXDKl5STLHkT1BZvsNQQekExRhlkOrAdHoOToiZ9fUgeOFr0Odhyehcv" + "\r" +
                    "+kk3bHxfbz1Dv7GiNZtNRADfIdBbh4QZXKYY0a95Bk3Tckc0/yN/TSyJzzyGTpDd" + "\r" +
                    "JLcuPDLvQjgQmdhaXsg7SsNT6QKBgQDtgljhucgTWVlday1CeaUeCVTzqY1Eolnj" + "\r" +
                    "RM5Fv0VfwimOCr0mTHQsUaK0/hBNIVUSiDFSRBZMAtIm9iLH/d7eNXX6tKgcWsLL" + "\r" +
                    "mvKqJkHddwF09tik93bnyPt+ynPU4get1xK3Er1tf/Otb+CxTU6oAzXwxnF7xel/" + "\r" +
                    "dhSO4GIn0QKBgEeufMpHCdu3noqtTwI3uLMzm5NmiVJYlZcrP4j6S7Go/cTrxEof" + "\r" +
                    "T6oHpi7C7sjtzP2qu1uo+jo4xk9u+1/AQFQsJUEsoGNbu8CQoY2b8cHwwwvzpK60" + "\r" +
                    "a5rSd0R99wbjLGFaoImbKPZ8CXwCwMV7bNcrEUMSQ2mrc3WjnO3c8nXZAoGALkDz" + "\r" +
                    "REpk73e4EpxbvRVplZblp2o+q74eWUc+EJE2Vna+lv36Zin/ed4QHMVZsVurcKd7" + "\r" +
                    "S3UdDoKCILpQfbgwHgA1ULS8BIGcbABp/77hltqlOv0TpdTXoD4g1EljE3NNYYqA" + "\r" +
                    "B40rvNZtQzqFfKH8jnXJnHFZCmy5k2wQht6l3vECgYB/9sDR75p07LCbl6QyOjTZ" + "\r" +
                    "gYHcYxT1suIfOC2AYA2cfvDSu+vkB6QJ7o9eAK/GAyY5UmC0kcH2NoWFd6rOYrlW" + "\r" +
                    "F4llOlEAscvfBxkrjYixtVHLrWmOZ0zrpaaHw4Y/HT2nTqKFPct/9WWxDIyZ9gRB" + "\r" +
                    "KWytbrb9DK+pFo/TiYr68Q==" + "\r";

    private static final String REQUEST_PUBLIC_KEY =
            "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA4TuJ7TmJ7rd6UWNrmiNE" + "\r" +
                    "OUJkDFuLyV+Snuj0ARmz0E68Pe9RhmWKV8NZG+UMY9NAObWCXtNtIEAhgQlfasD1" + "\r" +
                    "BPhD+HS3d5hMl50M4Dl4oW69QfQ+WKPG4xklXUIkoBgOBSG4OcamleN1pdmq8cli" + "\r" +
                    "LvlOqCl27vrXg7LAcTfGGjjAMvmQ4Faxhu/P8J2dOejvmAUB7Ez3hoiol6UKsCpd" + "\r" +
                    "QuVqdR54peRX6I4jUlBO2geHh/HwDGGT6sOO2b7vXU5nJf99j4G1SQbYRRFSEDtH" + "\r" +
                    "3VqwIiPx2Ks0vmNr5wb5RoxxDXFfqMK6gXvfT3lB4jiCsQqrQkPS0le/TMg7ynIA" + "\r" +
                    "OQIDAQAB" + "\r";
    @Autowired
    private LicenseMapper licenseMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private PayOrderMapper payOrderMapper;
    @Autowired
    private TemplateEngine templateEngine;
    @Autowired
    private YunBiaoService yunBiaoService;

    private final static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @ResponseBody
    @Transactional(timeout = 600000)
    @PostMapping(value = "/license/generate")
    public JsonResult generate(String productCode, String encryptData) {
        if (!StringUtils.hasText(productCode) || !StringUtils.hasText(encryptData)) {
            return new JsonResult(-1, "生成注册码失败");
        }

        Product product = productMapper.getProductByCode(productCode);
        if (product == null) {
            return new JsonResult(-2, "生成注册码失败");
        }

        RSAHelper rsaHelper = new RSAHelper();
        try {
            System.out.println(encryptData);
            rsaHelper.loadPrivateKey(REQUEST_PRIVATE_KEY);
            byte[] decryptData = rsaHelper.decrypt(rsaHelper.getPrivateKey(), new Base64().decode(encryptData));
            String strData = new String(decryptData);
            if (strData == null) {
                return new JsonResult(-3, "生成注册码失败");
            }

            PayOrder payOrder = payOrderMapper.getPayOrderByDeviceNo(strData);
            if (payOrder != null) {
                License license = licenseMapper.getLicenseById(Long.valueOf(payOrder.getLicenseId()));
                if (license == null) {
                    return new JsonResult(-7, "生成注册码失败");
                }
                JSONObject responseJson = new JSONObject();
                responseJson.put("SN", license.getSerialNumber());
                rsaHelper.loadPublicKey(RESPONSE_PUBLIC_KEY);
                byte[] responseData = rsaHelper.encrypt(rsaHelper.getPublicKey(), responseJson.toJSONString().getBytes());
                String responseCode = new Base64().encodeToString(responseData);
                return new JsonResult(0, "生成注册码成功", responseCode);
            }

            String accessToken = yunBiaoService.getAccessToken();
            if (!StringUtils.hasText(accessToken)) {
                return new JsonResult(-4, "生成注册码失败");
            }

            OrderInfo currentOrderInfo = null;
            List<OrderInfo> orderInfoList = yunBiaoService.getPayDetail(accessToken, strData, null);
            for (OrderInfo orderInfo : orderInfoList) {
                if (orderInfo.getPayStatus() == 1) {
                    if (currentOrderInfo != null) {
                        if (currentOrderInfo.getPayTime() != null && sdf.parse(currentOrderInfo.getPayTime()).after(sdf.parse(orderInfo.getPayTime()))) {
                            currentOrderInfo = orderInfo;
                        }
                    } else {
                        currentOrderInfo = orderInfo;
                    }
                }
            }
            if (currentOrderInfo == null) {
                return new JsonResult(-5, "生成注册码失败");
            }

            String serialNumber = SerialNumberUtils.generateComplexSerialNumber(12);
            License license = licenseMapper.getLicenseBySerialNumber(serialNumber);
            if (license != null) {
                return new JsonResult(-6, "生成注册码失败");
            }
            license = new License();
            license.setSerialNumber(serialNumber);
            license.setProduct(product);
            Customer customer = new Customer();
            customer.setId(66L);
            license.setCustomer(customer);
            int trial = Integer.parseInt(currentOrderInfo.getExpireDate());
            license.setTrial(trial);
            license.setCreatedOn(new Date());
            license.setRegistered(false);
            license.setDeleted(false);
            licenseMapper.insertLicense(license);

            payOrder = new PayOrder();
            payOrder.setDeviceNo(strData);
            payOrder.setExpireMonth(currentOrderInfo.getExpireDate());
            payOrder.setLicenseId(Math.toIntExact(license.getId()));
            payOrder.setOrderNum(currentOrderInfo.getOrderNum());
            payOrder.setPayTime(currentOrderInfo.getPayTime());
            payOrder.setPayType(currentOrderInfo.getPayType());
            payOrderMapper.insert(payOrder);

            JSONObject responseJson = new JSONObject();
            responseJson.put("SN", serialNumber);
            responseJson.put("AT", currentOrderInfo.getPayTime());
            rsaHelper.loadPublicKey(RESPONSE_PUBLIC_KEY);
            byte[] responseData = rsaHelper.encrypt(rsaHelper.getPublicKey(), responseJson.toJSONString().getBytes());
            String responseStr = new Base64().encodeToString(responseData);

            return new JsonResult(0, "生成注册码成功", responseStr);
        } catch (Exception e) {
            logger.error(e.getLocalizedMessage());
            return new JsonResult(-9, "生成注册码失败");
        }
    }

    @ResponseBody
    @PostMapping(value = "/license/register")
    public JsonResult register(String productCode, String encryptData, HttpServletRequest request) {
        if (!StringUtils.hasText(productCode) || !StringUtils.hasText(encryptData)) {
            return new JsonResult(-1, "注册失败");
        }

        Product product = productMapper.getProductByCode(productCode);
        if (product == null) {
            return new JsonResult(-2, "注册失败");
        }

        RSAHelper rsaHelper = new RSAHelper();
        try {
            rsaHelper.loadPrivateKey(REQUEST_PRIVATE_KEY);
            byte[] decryptData = rsaHelper.decrypt(rsaHelper.getPrivateKey(), new Base64().decode(encryptData));
            String strData = new String(decryptData);
            if (strData == null || strData.length() < 12) {
                return new JsonResult(-3, "注册失败");
            }

            String serialNumber = strData.substring(0, 12).toUpperCase();
            License license = licenseMapper.getLicenseBySerialNumber(serialNumber);
            if (license == null || !license.getProduct().getId().equals(product.getId())) {
                return new JsonResult(-4, "注册失败");
            }
            if (license.getRegistered() || license.getDeleted()) {
                if (!strData.equals(new String(rsaHelper.decrypt(rsaHelper.getPrivateKey(), new Base64().decode(license.getRequestCode()))))) {
                    return new JsonResult(-5, "注册失败");
                }
            }

            if (license.getActivateOn() == null) {
                license.setActivateOn(new Date());
            }

            JSONObject responseJson = new JSONObject();
            responseJson.put("PC", productCode);
            responseJson.put("SN", serialNumber);
            responseJson.put("TR", license.getTrial());
            responseJson.put("ED", strData);

            responseJson.put("I1", license.getInteger1());
            responseJson.put("I2", license.getInteger2());
            responseJson.put("I3", license.getInteger3());
            responseJson.put("S1", license.getString1());
            responseJson.put("S2", license.getString2());
            responseJson.put("S3", license.getString3());
            responseJson.put("CT", new DateTime(license.getCreatedOn()).toString("yyyy-MM-dd"));
            responseJson.put("AT", new DateTime(license.getActivateOn()).toString("yyyy-MM-dd HH:mm:ss"));
            rsaHelper.loadPublicKey(RESPONSE_PUBLIC_KEY);
            byte[] responseData = rsaHelper.encrypt(rsaHelper.getPublicKey(), responseJson.toJSONString().getBytes());
            String responseStr = new Base64().encodeToString(responseData);

            license.setRequestCode(encryptData);
            license.setResponseCode(responseStr);
            license.setDecryptRequest(strData);
            license.setModifiedOn(new Date());
            license.setRegistered(true);
            license.setLastIp(request.getRemoteAddr());
            licenseMapper.updateByPrimaryKeySelective(license);

            return new JsonResult(0, "注册成功", responseStr);
        } catch (Exception e) {
            logger.error(e.getLocalizedMessage());
            return new JsonResult(-9, "注册失败");
        }
    }

    /**
     * 兼容多个无线网卡
     */
    @ResponseBody
    @PostMapping(value = "/license/register2")
    public JsonResult register2(String productCode, String encryptData, HttpServletRequest request) {
        if (!StringUtils.hasText(productCode) || !StringUtils.hasText(encryptData)) {
            return new JsonResult(-1, "注册失败");
        }

        Product product = productMapper.getProductByCode(productCode);
        if (product == null) {
            return new JsonResult(-2, "注册失败");
        }

        RSAHelper rsaHelper = new RSAHelper();
        try {
            rsaHelper.loadPrivateKey(REQUEST_PRIVATE_KEY);
            byte[] decryptData = rsaHelper.decrypt(rsaHelper.getPrivateKey(), new Base64().decode(encryptData));
            String strData = new String(decryptData);
            if (strData == null || strData.length() < 12) {
                return new JsonResult(-3, "注册失败");
            }

            String serialNumber = strData.substring(0, 12).toUpperCase();
            License license = licenseMapper.getLicenseBySerialNumber(serialNumber);
            if (license == null || !license.getProduct().getId().equals(product.getId())) {
                return new JsonResult(-4, "注册失败");
            }
            if(license.getDeleted()){
                return new JsonResult(-4, "注册失败（注册码已失效）");
            }
            if (license.getRegistered()) {
                Boolean isSuccess = false;
                List<String> macAddresses = getMacAddresses(strData);
                List<String> macAddresses1 = getMacAddresses(new String(rsaHelper.decrypt(rsaHelper.getPrivateKey(), new Base64().decode(license.getRequestCode()))));
                for (String macAddress : macAddresses) {
                    for (String macAddress1 : macAddresses1) {
                        if (macAddress.equals(macAddress1)) {
                            isSuccess = true;
                            break;
                        }
                    }
                }
                if (!isSuccess) {
                    return new JsonResult(-5, "注册失败");
                } else {
                    return new JsonResult(0, "注册成功[重复注册]", license.getResponseCode());
                }
            }
            if (license.getActivateOn() == null) {
                license.setActivateOn(new Date());
            }

            JSONObject responseJson = new JSONObject();
            responseJson.put("PC", productCode);
            responseJson.put("SN", serialNumber);
            responseJson.put("TR", license.getTrial());
            if (!license.getRegistered()) {
                responseJson.put("ED", strData);
            } else {
                responseJson.put("ED", new String(rsaHelper.decrypt(rsaHelper.getPrivateKey(), new Base64().decode(license.getRequestCode()))));
            }

            responseJson.put("I1", license.getInteger1());
            responseJson.put("I2", license.getInteger2());
            responseJson.put("I3", license.getInteger3());
            responseJson.put("S1", license.getString1());
            responseJson.put("S2", license.getString2());
            responseJson.put("S3", license.getString3());
            responseJson.put("CT", new DateTime(license.getCreatedOn()).toString("yyyy-MM-dd"));
            responseJson.put("AT", new DateTime(license.getActivateOn()).toString("yyyy-MM-dd HH:mm:ss"));
            rsaHelper.loadPublicKey(RESPONSE_PUBLIC_KEY);
            byte[] responseData = rsaHelper.encrypt(rsaHelper.getPublicKey(), responseJson.toJSONString().getBytes());
            String responseStr = new Base64().encodeToString(responseData);

            if (!license.getRegistered()) {
                license.setRequestCode(encryptData);
                license.setResponseCode(responseStr);
                license.setDecryptRequest(strData);
            }
            license.setModifiedOn(new Date());
            license.setRegistered(true);
            license.setLastIp(request.getRemoteAddr());
            licenseMapper.updateByPrimaryKeySelective(license);

            return new JsonResult(0, "注册成功", responseStr);
        } catch (Exception e) {
            logger.error(e.getLocalizedMessage());
            return new JsonResult(-9, "注册失败");
        }
    }

    @ResponseBody
    @PostMapping(value = "/license/unregister")
    public JsonResult unregister(String productCode, String encryptData, HttpServletRequest request) {
        if (!StringUtils.hasText(productCode) || !StringUtils.hasText(encryptData)) {
            return new JsonResult(-1, "注销失败");
        }

        Product product = productMapper.getProductByCode(productCode);
        if (product == null) {
            return new JsonResult(-2, "注销失败");
        }

        RSAHelper rsaHelper = new RSAHelper();
        try {
            rsaHelper.loadPrivateKey(REQUEST_PRIVATE_KEY);
            byte[] decryptData = rsaHelper.decrypt(rsaHelper.getPrivateKey(), new Base64().decode(encryptData));
            String strData = new String(decryptData);
            if (strData == null || strData.length() < 12) {
                return new JsonResult(-3, "注销失败");
            }

            String serialNumber = strData.substring(0, 12).toUpperCase();
            License license = licenseMapper.getLicenseBySerialNumber(serialNumber);
            if (license == null || !license.getProduct().getId().equals(product.getId())) {
                return new JsonResult(-4, "注销失败");
            }
            if (!license.getRegistered()) {
                return new JsonResult(-5, "注销失败");
            }
            Boolean isExist = false;
            List<String> macAddresses = getMacAddresses(strData);
            List<String> macAddresses1 = getMacAddresses(new String(rsaHelper.decrypt(rsaHelper.getPrivateKey(), new Base64().decode(license.getRequestCode()))));
            for (String macAddress : macAddresses) {
                for (String macAddress1 : macAddresses1) {
                    if (macAddress.equals(macAddress1)) {
                        isExist = true;
                        break;
                    }
                }
            }
            if (!isExist) {
                return new JsonResult(-6, "注销失败");
            }

            license.setRequestCode(null);
            license.setResponseCode(null);
            license.setDecryptRequest(strData);
            license.setModifiedOn(new Date());
            license.setRegistered(false);
            license.setLastIp(request.getRemoteAddr());
            licenseMapper.updateByPrimaryKeySelective(license);

            return new JsonResult(0, "注销成功");
        } catch (Exception ex) {
            return new JsonResult(-9, "注销失败");
        }
    }

    @ResponseBody
    @PostMapping(value = "/license/verify")
    public JsonResult verify(String productCode, String encryptData, HttpServletRequest request) {
        if (!StringUtils.hasText(productCode) || !StringUtils.hasText(encryptData)) {
            return new JsonResult(-1, "校验失败");
        }

        Product product = productMapper.getProductByCode(productCode);
        if (product == null) {
            return new JsonResult(-2, "校验失败");
        }
        RSAHelper rsaHelper = new RSAHelper();
        try {
            rsaHelper.loadPrivateKey(REQUEST_PRIVATE_KEY);
            byte[] decryptData = rsaHelper.decrypt(rsaHelper.getPrivateKey(), new Base64().decode(encryptData));
            String strData = new String(decryptData);
            if (strData == null || strData.length() < 12) {
                return new JsonResult(-3, "校验失败");
            }

            String serialNumber = strData.substring(0, 12).toUpperCase();
            License license = licenseMapper.getLicenseBySerialNumber(serialNumber);
            if (license == null || !license.getProduct().getId().equals(product.getId())) {
                return new JsonResult(-4, "校验失败");
            }
            if (!license.getRegistered()) {
                return new JsonResult(-5, "校验失败");
            }
            Boolean isExist = false;
            List<String> macAddresses = getMacAddresses(strData);
            List<String> macAddresses1 = getMacAddresses(new String(rsaHelper.decrypt(rsaHelper.getPrivateKey(), new Base64().decode(license.getRequestCode()))));
            for (String macAddress : macAddresses) {
                for (String macAddress1 : macAddresses1) {
                    if (macAddress.equals(macAddress1)) {
                        isExist = true;
                        break;
                    }
                }
            }
            if (!isExist) {
                return new JsonResult(-6, "校验失败");
            }

            return new JsonResult(0, "校验成功");
        } catch (Exception ex) {
            return new JsonResult(-9, "校验失败");
        }
    }

    public List<String> getMacAddresses(String str) {
        List<String> result = new ArrayList<>();
        int count = str.length() / 12;
        for (int i = 1; i < count; i++) {
            result.add(str.substring(i * 12, (i + 1) * 12));
        }
        return result;
    }

    private String getMailText(String serialNumber) {
        Context context = new Context();
        context.setVariable("serialNumber", serialNumber);
        return templateEngine.process("license-register", context);
    }

    @ModelAttribute("products")
    public List<Product> populateProduct() {
        return productMapper.getProducts();
    }

    @GetMapping(value = "/license/offline-register")
    public String OfflineRegister(Model model) {
        RegisterModel registerModel = new RegisterModel();

        model.addAttribute("registerModel", registerModel);

//        var registerModel = new RegisterModel
//        {
//            AvailableProducts = _productService.GetAllProducts(null, 0, int.MaxValue).Select(c = > new SelectListItem() {
//                Value=c.Id.ToString(),
//                Text=c.Name
//            }).ToList()
//        };

        return "front/license/offline-register";
    }

//    public ActionResult OfflineRegister(RegisterModel model) {
//        if (ModelState.IsValid) {
//            var product = _productService.GetProductById(model.ProductId);
//            if (product == null) {
//                ModelState.AddModelError("", "注册失败");
//            }
//            try {
//                string decryptData = RSAHelper.RSADecrypt(model.RequestCode, Encoding.UTF8.GetBytes(RequestPrivateKey));
//                string serialNumber = decryptData.Substring(0, 12);
//                var license = _licenseService.GetLicenseBySerialNumber(serialNumber);
//                if (license == null || license.Activated == true) {
//                    ModelState.AddModelError("", "注册失败");
//                } else {
//                    var response = JsonConvert.SerializeObject(new
//                    {
//                        PC = product.Code,
//                                SN = serialNumber,
//                                ED = decryptData,
//                                I1 = license.Integer1,
//                                I2 = license.Integer2,
//                                I3 = license.Integer3,
//                                S1 = license.String1,
//                                S2 = license.String2,
//                                S3 = license.String3,
//                        //DateTime1 = license.DateTime1,
//                        //DateTime2 = license.DateTime2
//                    });
//                    var responseData = RSAHelper.RSAEncrypt(response, ResponsePublicKey);
//
//                    license.RequestCode = model.RequestCode;
//                    license.ResponseCode = responseData;
//                    license.ModifiedOn = DateTime.Now;
//                    license.ActivateOn = DateTime.Now;
//                    license.Activated = true;
//                    _licenseService.UpdateLicense(license);
//
//                    model.ResponseCode = responseData;
//                }
//            } catch (Exception) {
//                ModelState.AddModelError("", "注册失败");
//            }
//        }
//
//        model.AvailableProducts =
//                _productService.GetAllProducts(null, 0, int.MaxValue).Select(c = > new SelectListItem() {
//                    Value=c.Id.ToString(),
//                    Text=c.Name
//                }).ToList();
//        return View(model);
//    }
}
