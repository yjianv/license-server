package com.clovsoft.license.web.admin.model;

/**
 * Created by Jesse on 2014/11/7.
 */
public class DecodeModel {
    private String requestCode;
    private String requestDecode;

    public DecodeModel() {
    }

    public DecodeModel(String requestCode, String requestDecode) {
        this.requestCode = requestCode;
        this.requestDecode = requestDecode;
    }

    public String getRequestCode() {
        return requestCode;
    }

    public void setRequestCode(String requestCode) {
        this.requestCode = requestCode;
    }

    public String getRequestDecode() {
        return requestDecode;
    }

    public void setRequestDecode(String requestDecode) {
        this.requestDecode = requestDecode;
    }

    @Override
    public String toString() {
        return "DecodeModel{" +
                "requestCode='" + requestCode + '\'' +
                ", requestDecode='" + requestDecode + '\'' +
                '}';
    }
}
