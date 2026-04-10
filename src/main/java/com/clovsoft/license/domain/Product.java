package com.clovsoft.license.domain;

/**
 * Created by Jesse on 2014/9/27.
 */
public class Product {
    private Long id;
    private String code;
    private String name;
    private Integer orderNo;

    public Product() {
    }

    public Product(Long id, String code, String name,Integer orderNo) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.orderNo = orderNo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(Integer orderNo) {
        this.orderNo = orderNo;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Product{");
        sb.append("id=").append(id);
        sb.append(", code='").append(code).append('\'');
        sb.append(", name='").append(name).append('\'');
        sb.append(", orderNo=").append(orderNo);
        sb.append('}');
        return sb.toString();
    }
}
