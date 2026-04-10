package com.clovsoft.license.domain;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * license
 *
 * @author jimmy
 * @date 2019-09-04T13:45:28.584+08:00
 */
@Data
public class License {
    /**
     *
     */
    private Long id;

    /**
     *
     */
    private Long customerId;

    private String customerName;

    /**
     *
     */
    private Long productId;

    private String productName;

    /**
     *
     */
    private String serialNumber;

    /**
     *
     */
    private Integer integer1;

    /**
     *
     */
    private Integer integer2;

    /**
     *
     */
    private Integer integer3;

    /**
     *
     */
    private String string1;

    /**
     *
     */
    private String string2;

    /**
     *
     */
    private String string3;

    /**
     *
     */
    private Integer trial;

    /**
     *
     */
    private Date datetime1;

    /**
     *
     */
    private Date datetime2;

    /**
     *
     */
    private String requestCode;

    /**
     *
     */
    private String responseCode;

    /**
     *
     */
    private Date createdOn;

    /**
     *
     */
    private Date modifiedOn;

    /**
     *
     */
    @DateTimeFormat(pattern="yyyy-MM-dd hh:mm:ss")
    private Date activateOn;

    /**
     *
     */
    private Boolean registered;

    /**
     *
     */
    private Boolean deleted;

    /**
     *
     */
    private String lastIp;

    /**
     *
     */
    private String remark;

    private String decryptRequest;

    private Integer userId;


    private Customer customer;
    private Product product;
}