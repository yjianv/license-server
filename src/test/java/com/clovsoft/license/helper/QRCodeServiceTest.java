package com.clovsoft.license.helper;

import com.clovsoft.license.service.QRCodeService;
import org.junit.Test;

import java.io.File;
import java.util.LinkedList;
import java.util.List;

/**
 * Created by Jesse on 2014/11/15.
 */
public class QRCodeServiceTest {

    QRCodeService qrCodeService = new QRCodeService();

    //@Test
    public void generateXsl() {

        List<String> rcodes = new LinkedList<>();
        rcodes.add("10000000001");
        rcodes.add("10000000002");
        rcodes.add("10000000003");
        rcodes.add("10000000004");
        rcodes.add("10000000005");
        rcodes.add("10000000006");
        rcodes.add("10000000007");
        rcodes.add("10000000008");
        rcodes.add("10000000009");
        rcodes.add("10000000010");
        rcodes.add("10000000011");
        rcodes.add("10000000012");

        qrCodeService.generateXsl("d:" + File.separator + "test.xls", rcodes);

    }

}
