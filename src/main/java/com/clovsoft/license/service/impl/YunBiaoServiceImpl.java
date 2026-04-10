package com.clovsoft.license.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.clovsoft.license.domain.OrderInfo;
import com.clovsoft.license.service.YunBiaoService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class YunBiaoServiceImpl implements YunBiaoService {

    private final static String APP_ID = "yb4A1D96AB72FFA98F";
    private final static String APP_SECRET = "14bab8f6bd8949fba6e5b2c51fd08d67";

    @Override
    public String getAccessToken() throws IOException {
        Document document = Jsoup
                .connect("http://www.yunbiaowulian.com/api/token.html")
                .data("appid", APP_ID)
                .data("appsecret", APP_SECRET)
                .get();
        JSONObject json = JSONObject.parseObject(document.body().text());
        if (json == null) {
            return null;
        }
        System.out.println(json.toJSONString());
        String token = json.getString("accesstoken");
        return token;
    }

    @Override
    public String getPayUrl(String token, String deviceNo, String softType) throws IOException {
        Document document = Jsoup
                .connect("http://www.yunbiaowulian.com/api/soft/pay.html")
                .data("accessToken", token)
                .data("deviceNo", deviceNo)
                .data("softType", softType)
                .get();
        JSONObject json = JSONObject.parseObject(document.body().text());
        if (json == null) {
            return null;
        }
        System.out.println(json.toJSONString());
        if (1 == json.getInteger("status")) {
            return json.getString("payurl");
        }
        return null;
    }

    @Override
    public List<OrderInfo> getPayDetail(String token, String deviceNo, String orderNum) throws IOException {
        Document document = Jsoup
                .connect("http://www.yunbiaowulian.com/api/soft/paydetail.html")
                .data("accessToken", token)
                .data("deviceNo", deviceNo)
                .get();
        JSONObject json = JSONObject.parseObject(document.body().text());
        // [{"payType":"1","payTime":"2018-01-17 17:56:37","orderNum":"YBSOFT15161829938215954","expireDate":"12","deviceNo":"E4F89C246C33","payStatus":"0"},{"payType":"1","payTime":"2018-01-22 11:34:03","orderNum":"YBSOFT15165920431774022","expireDate":"12","deviceNo":"E4F89C246C33","payStatus":"1"},{"payType":"1","payTime":"2018-01-22 11:49:11","orderNum":"YBSOFT1516592950873739","expireDate":"12","deviceNo":"E4F89C246C33","payStatus":"0"}],"status":"1"}
        System.out.println(json.toJSONString());
        if ("1".equals(json.getString("status"))) {
            List<OrderInfo> orderInfoList = new ArrayList<>();
            JSONArray orderInfoArray = json.getJSONArray("orderInfo");
            for (int i = 0; i < orderInfoArray.size(); i++) {
                String str = orderInfoArray.getJSONObject(i).toJSONString();
                OrderInfo orderInfo = JSON.parseObject(str, OrderInfo.class);
                orderInfoList.add(orderInfo);
            }
            return orderInfoList;
        }

        return null;
    }

}
