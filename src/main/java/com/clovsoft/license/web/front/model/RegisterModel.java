package com.clovsoft.license.web.front.model;

/**
 * Created by Jesse on 2014/10/30.
 */
public class RegisterModel {

    private String serialNumber;
    private int productId;
    private String requestCode;
    private String responseCode;

    public RegisterModel() {
    }

    public RegisterModel(String serialNumber, int productId, String requestCode, String responseCode) {
        this.serialNumber = serialNumber;
        this.productId = productId;
        this.requestCode = requestCode;
        this.responseCode = responseCode;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getRequestCode() {
        return requestCode;
    }

    public void setRequestCode(String requestCode) {
        this.requestCode = requestCode;
    }

    public String getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    // public IList<SelectListItem> AvailableProducts;

}
