package com.clovsoft.license.service;

import com.clovsoft.license.domain.OrderInfo;

import java.io.IOException;
import java.util.List;

public interface YunBiaoService {

    String getAccessToken() throws IOException;

    String getPayUrl(String token, String deviceNo, String softType) throws IOException;

    List<OrderInfo> getPayDetail(String token, String deviceNo, String orderNum) throws IOException;

}
