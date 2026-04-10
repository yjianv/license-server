package com.clovsoft.license.domain;

/**
 * @author tommy.yang
 */
public class OrderInfo {
    private String payType;
    private String payTime;
    private String orderNum;
    private String expireDate;
    private String deviceNo;
    private Integer payStatus;

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    public String getPayTime() {
        return payTime;
    }

    public void setPayTime(String payTime) {
        this.payTime = payTime;
    }

    public String getOrderNum() {
        return orderNum;
    }

    public void setOrderNum(String orderNum) {
        this.orderNum = orderNum;
    }

    public String getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(String expireDate) {
        this.expireDate = expireDate;
    }

    public String getDeviceNo() {
        return deviceNo;
    }

    public void setDeviceNo(String deviceNo) {
        this.deviceNo = deviceNo;
    }

    public Integer getPayStatus() {
        return payStatus;
    }

    public void setPayStatus(Integer payStatus) {
        this.payStatus = payStatus;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("OrderInfo{");
        sb.append("payType='").append(payType).append('\'');
        sb.append(", payTime='").append(payTime).append('\'');
        sb.append(", orderNum='").append(orderNum).append('\'');
        sb.append(", expireDate='").append(expireDate).append('\'');
        sb.append(", deviceNo='").append(deviceNo).append('\'');
        sb.append(", payStatus=").append(payStatus);
        sb.append('}');
        return sb.toString();
    }
}
