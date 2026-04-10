package com.clovsoft.license.mapper;

import com.clovsoft.license.domain.License;
import org.apache.ibatis.annotations.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Created by Jesse on 2014/9/29.
 */
public interface LicenseMapper {

    int insertSelective(License record);

    int updateByPrimaryKeySelective(License record);

    License selectByPrimaryKey(Long id);

    List<License> getLicenseList(@Param("productName") String productName, @Param("customerName") String customerName, @Param("serialNumber") String serialNumber, @Param("beginCreateDate") Date beginCreateDate, @Param("endCreateDate") Date endCreateDate, @Param("decryptRequest") String decryptRequest);

    @Select("select id, product_id as 'product.id', serial_number as serialNumber, integer1, integer2, integer3, string1, string2, string3, datetime1, datetime2, trial, request_code as requestCode, response_code as responseCode, created_on as createdOn, modified_on as modifiedOn, activate_on as activateOn, registered, remark from license where id = #{id}")
    License getLicenseById(Long id);

    @Select("SELECT l.id, l.customer_id AS 'customer.id', l.product_id AS 'product.id', c.name AS 'customer.name', p.name AS 'product.name', l.serial_number AS serialNumber, l.integer1, l.integer2, l.integer3, l.string1, l.string2, l.string3, l.datetime1, l.datetime2, l.trial, l.request_code AS requestCode, l.response_code AS responseCode, l.created_on AS createdOn, l.modified_on AS modifiedOn, l.activate_on AS activateOn, l.registered, l.remark, l.deleted FROM license l LEFT JOIN customer c ON l.customer_id=c.id LEFT JOIN product p ON l.product_id=p.id WHERE l.serial_number = #{serialNumber}")
    License getLicenseBySerialNumber(String serialNumber);

    //@Select("select id, customer_id as 'customer.id', product_id as 'product.id', serial_number as serialNumber, integer1, integer2, integer3, string1, string2, string3, datetime1, datetime2, request_code as requestCode, response_code as responseCode, created_on as createdOn, modified_on as modifiedOn, activate_on as activateOn, 'deleted', remark from license")
    @Select("select l.*, c.name as cName, p.name as pName, p.code as pCode from license l LEFT JOIN customer c ON l.customer_id=c.id LEFT JOIN product p ON l.product_id=p.id where l.deleted = false ORDER BY l.created_on DESC, l.id DESC")
    @ResultMap("com.clovsoft.license.mapper.LicenseMapper.LicenseWithCustomerAndProductResult")
    List<License> getLicenses();

    @Select("select l.*, c.name as cName, p.name as pName, p.code as pCode from license l LEFT JOIN customer c ON l.customer_id=c.id LEFT JOIN product p ON l.product_id=p.id where l.deleted = false and l.serial_number like concat('%', #{serialNumber}, '%') ORDER BY l.created_on DESC, l.id DESC")
    @ResultMap("com.clovsoft.license.mapper.LicenseMapper.LicenseWithCustomerAndProductResult")
    List<License> getLicensesBySerialNumber(String serialNumber);

    @Select("select l.*, c.name as cName, p.name as pName, p.code as pCode from license l LEFT JOIN customer c ON l.customer_id=c.id LEFT JOIN product p ON l.product_id=p.id where l.deleted = false and l.customer_id = #{customerId} ORDER BY l.created_on DESC, l.id DESC")
    @ResultMap("com.clovsoft.license.mapper.LicenseMapper.LicenseWithCustomerAndProductResult")
    List<License> getLicensesByCustomer(Integer customerId);

    @Select("select l.*, c.name as cName, p.name as pName, p.code as pCode from license l LEFT JOIN customer c ON l.customer_id=c.id LEFT JOIN product p ON l.product_id=p.id where l.deleted = false and l.customer_id = #{customerId} and l.serial_number like concat('%', #{serialNumber}, '%') ORDER BY l.created_on DESC, l.id DESC")
    @ResultMap("com.clovsoft.license.mapper.LicenseMapper.LicenseWithCustomerAndProductResult")
    List<License> getLicensesByCustomerAndSerialNumber(LicenseSearch licenseSearch);

    @Insert("insert into license(customer_id, product_id, serial_number, integer1, integer2, integer3, string1, string2, string3, trial, request_code, response_code, created_on,registered, deleted, remark) values(#{customer.id}, #{product.id}, #{serialNumber}, #{integer1}, #{integer2}, #{integer3}, #{string1}, #{string2}, #{string3}, #{trial}, #{requestCode}, #{responseCode}, #{createdOn}, #{registered}, #{deleted}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertLicense(License license);

    @Update("UPDATE license SET request_code=#{requestCode}, response_code=#{responseCode}, modified_on=#{modifiedOn}, activate_on=#{activateOn}, registered=#{registered}, last_ip=#{lastIP}  where id=#{id}")
    void registerLicense(License license);

    @Update("UPDATE license SET deleted = true where id= #{id}")
    void deleteLicense(Long id);

    @Select("SELECT l.id, l.customer_id as 'customer.id', l.product_id as 'product.id', l.serial_number as serialNumber, c.name as 'customer.name', p.name as 'product.name' FROM license l LEFT JOIN customer c ON l.customer_id=c.id LEFT JOIN product p ON l.product_id=p.id WHERE l.registered=1 ORDER BY l.modified_on DESC LIMIT 20")
    List<License> getRegisteredLicensesTop20();

    @Select("SELECT COUNT(serial_number) AS scount, DATE_FORMAT(modified_on,'%Y-%m-%d') AS sdate FROM license WHERE registered=1 GROUP BY sdate ORDER BY sdate DESC LIMIT 7")
    List<Map<String, Object>> getLicenseStatisticalLast7Day();

    List<License> listLicenses(@Param("customerId") Integer customerId, @Param("userId") Integer userId, @Param("serialNumber") String serialNumber);
}
