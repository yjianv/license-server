package com.clovsoft.license.domain;

import lombok.Data;

import java.util.Date;

/**
 * user
 * @author jimmy
 * @date 2019-09-07T18:00:18.959+08:00
 */
@Data
public class User {
    /**
     */
    private Integer id;

    /**
     */
    private Integer customerId;

    /**
     */
    private String userName;

    /**
     */
    private String password;

    /**
     */
    private String email;

    /**
     */
    private Boolean deleted;

    /**
     */
    private Date createdOn;


    private String customerName;
}