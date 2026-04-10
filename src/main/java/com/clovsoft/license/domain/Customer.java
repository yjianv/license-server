package com.clovsoft.license.domain;

/**
 * Created by Jesse on 2014/9/27.
 */
public class Customer {
    private Long id;
    private String name;
    private Boolean deleted;
    private Integer orderNo;

    public Customer() {
    }

    public Customer(Long id, String name, Integer orderNo) {
        this.id = id;
        this.name = name;
        this.orderNo = orderNo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public Integer getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(Integer orderNo) {
        this.orderNo = orderNo;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Customer{");
        sb.append("id=").append(id);
        sb.append(", name='").append(name).append('\'');
        sb.append(", deleted=").append(deleted);
        sb.append(", orderNo=").append(orderNo);
        sb.append('}');
        return sb.toString();
    }
}
