package com.clovsoft.license.helper;

import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

/**
 * Created by Jesse on 2014/11/18.
 */
public class MailHelper {

    public static void send(MailInfo mailInfo) {
        JavaMailSenderImpl senderImpl = new JavaMailSenderImpl();

        // 设定mail server
        senderImpl.setHost(mailInfo.getHost());
        senderImpl.setPort(mailInfo.getPort());

        // 建立邮件消息,发送简单邮件和html邮件的区别
        MimeMessage mailMessage = senderImpl.createMimeMessage();

        try {
            MimeMessageHelper messageHelper = new MimeMessageHelper(mailMessage, true, "utf-8");
            // 设置收件人，寄件人
            messageHelper.setFrom(mailInfo.getFrom());
            messageHelper.setTo(mailInfo.getTo());

            messageHelper.setSubject(mailInfo.getSubject());
            // true 表示启动HTML格式的邮件
            messageHelper.setText(mailInfo.getText(), true);
        } catch (MessagingException e) {
            e.printStackTrace();
        }

        senderImpl.setUsername(mailInfo.getUserName());  // 设置username
        senderImpl.setPassword(mailInfo.getPassword()); // 设置password

        Properties prop = new Properties();
        prop.put("mail.smtp.auth", "true");   // 将这个参数设为true，让服务器进行认证,认证用户名和密码是否正确
        prop.put("mail.smtp.timeout", "25000");
        senderImpl.setJavaMailProperties(prop);

        // 发送邮件
        senderImpl.send(mailMessage);
    }

}
