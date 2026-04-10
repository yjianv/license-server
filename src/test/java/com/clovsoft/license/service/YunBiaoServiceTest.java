package com.clovsoft.license.service;

import com.clovsoft.license.domain.OrderInfo;
import com.clovsoft.license.service.impl.YunBiaoServiceImpl;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;

/**
 * @author tommy.yang
 */
public class YunBiaoServiceTest {

    //@Test
    public void getPayDetail() throws IOException {
        YunBiaoServiceImpl yunBiaoService = new YunBiaoServiceImpl();
        String accessToken = yunBiaoService.getAccessToken();
        List<OrderInfo> payDetail = yunBiaoService.getPayDetail(accessToken, "123123123sdfsdf", null);
        System.out.println(payDetail);
    }
}