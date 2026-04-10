package com.clovsoft.license.helper;

import java.util.List;
import java.util.Properties;

/**
 * Created by Jesse on 2014/11/18.
 */
public class MailInfo {
    private String host;
    private int port;
    private String from;
    private String to;
    private String subject;
    private String text;
    private String userName;
    private String password;

    public MailInfo() {
    }

    public MailInfo(String host,int port, String from, String to, String subject, String text, String userName, String password) {
        this.host = host;
        this.port = port;
        this.from = from;
        this.to = to;
        this.subject = subject;
        this.text = text;
        this.userName = userName;
        this.password = password;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "MailInfo{" +
                "host='" + host + '\'' +
                ", port='" + port + '\'' +
                ", from='" + from + '\'' +
                ", to='" + to + '\'' +
                ", subject='" + subject + '\'' +
                ", text='" + text + '\'' +
                ", userName='" + userName + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}
