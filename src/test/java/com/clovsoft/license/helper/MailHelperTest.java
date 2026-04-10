package com.clovsoft.license.helper;

import org.junit.Test;

public class MailHelperTest {

    //@Test
    public void testSend() throws Exception {
        MailInfo mailInfo = new MailInfo();
        mailInfo.setHost("smtp.qq.com");
        mailInfo.setPort(25);
        mailInfo.setFrom("licenses@clovsoft.com");
        mailInfo.setTo("245848168@qq.com");
        mailInfo.setSubject("序列号被使用");
        mailInfo.setText("<h1>尊敬的用户：您有一条 245666555 的序列号在 移动软广 的产品上使用</h1>");
        mailInfo.setUserName("licenses@clovsoft.com");
        mailInfo.setPassword("Cl0vsoft_137");

        try {
            MailHelper.send(mailInfo);
        }catch (Exception ex){
            System.out.println(ex.getMessage());
        }
    }

}