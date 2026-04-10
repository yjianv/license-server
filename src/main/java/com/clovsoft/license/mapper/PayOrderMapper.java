package com.clovsoft.license.mapper;

import com.clovsoft.license.domain.PayOrder;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

/**
 * @author tommy.yang
 */
public interface PayOrderMapper {

    @Select("select id, license_id licenseId, device_no deviceNo, order_num orderNum, pay_time payTime, expire_month expireMonth, pay_type payType from pay_order where id = #{id}")
    PayOrder getPayOrderById(Integer id);

    @Select("select id, license_id licenseId, device_no deviceNo, order_num orderNum, pay_time payTime, expire_month expireMonth, pay_type payType from pay_order where device_no = #{deviceNo} limit 1")
    PayOrder getPayOrderByDeviceNo(String deviceNo);

    @Options(useGeneratedKeys = true)
    @Insert("insert into pay_order(license_id, device_no, order_num, pay_time, expire_month, pay_type) values(#{licenseId}, #{deviceNo}, #{orderNum}, #{payTime}, #{expireMonth}, #{payType})")
    void insert(PayOrder payOrder);

}
