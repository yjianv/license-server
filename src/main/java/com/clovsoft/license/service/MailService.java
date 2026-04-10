package com.clovsoft.license.service;

import com.clovsoft.license.helper.MailHelper;
import com.clovsoft.license.helper.MailInfo;
import org.springframework.stereotype.Service;

/**
 * Created by Jesse on 2014/11/18.
 */
@Service
public class MailService {

    public void sendRegisterInfo(String text, String toEmail) {
        MailInfo mailInfo = new MailInfo();
        mailInfo.setHost("smtp.qq.com");
        mailInfo.setPort(25);
        mailInfo.setFrom("licenses@clovsoft.com");
        mailInfo.setTo(toEmail);
        mailInfo.setSubject("序列号被使用");
        mailInfo.setText(text);
        mailInfo.setUserName("licenses@clovsoft.com");
        mailInfo.setPassword("Cl0vsoft_137");

        try {
            MailHelper.send(mailInfo);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
    }
}
