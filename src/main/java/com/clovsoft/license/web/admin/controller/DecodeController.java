package com.clovsoft.license.web.admin.controller;

import com.clovsoft.license.helper.RSAHelper;
import com.clovsoft.license.shiro.ShiroHelper;
import com.clovsoft.license.web.admin.model.DecodeModel;
import org.apache.commons.codec.binary.Base64;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * Created by Jesse on 2014/11/7.
 */
@Controller
public class DecodeController {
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

    @RequestMapping(value = "/admin/decode", method = RequestMethod.GET)
    public String index(Model model) {
        if(!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        DecodeModel decodeModel = new DecodeModel();
        model.addAttribute("decodeModel", decodeModel);

        return "admin/decode/index";
    }

    @RequestMapping(value = "/admin/decode", method = RequestMethod.POST)
    public String decode(@ModelAttribute DecodeModel decodeModel, Model model) {
        if(!ShiroHelper.subjectHasRole("admin")) {
            return "redirect:/customer/";
        }

        RSAHelper rsaHelper = new RSAHelper();
        try {
            rsaHelper.loadPrivateKey(REQUEST_PRIVATE_KEY);
            byte[] decryptData = rsaHelper.decrypt(rsaHelper.getPrivateKey(), new Base64().decode(decodeModel.getRequestCode()));
            String strDecode = new String(decryptData);
            decodeModel.setRequestDecode(strDecode);

            System.out.println(strDecode);
        } catch (Exception ex) {

        }

        return "admin/decode/index";
    }
}
