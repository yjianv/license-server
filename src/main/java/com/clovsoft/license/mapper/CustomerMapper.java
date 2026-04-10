package com.clovsoft.license.mapper;

import com.clovsoft.license.domain.Customer;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Created by Jesse on 2014/9/27.
 */
public interface CustomerMapper {

    @Select("select id, name, password, email, deleted, order_no as orderNo from customer where id = #{id}")
    Customer getCustomerById(Long id);

    @Select("select id, name, password, email, deleted, order_no as orderNo from customer where deleted = false order by order_no")
    List<Customer> getCustomers();

    @Insert("insert into customer(name, deleted, order_no) values(#{name}, #{deleted}, #{orderNo})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertCustomer(Customer customer);

    @Update("update customer set name=#{name}, password=#{password}, email=#{email}, deleted=#{deleted}, order_no=#{orderNo} where id=#{id}")
    void updateCustomer(Customer customer);

    @Delete("delete from customer where id = #{id}")
    void deleteCustomer(Long id);

    @Select("select id, name, password, email, deleted, order_no as orderNo from customer where name = #{name}")
    Customer getCustomerByName(String name);
}
