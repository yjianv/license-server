package com.clovsoft.license.mapper;

import com.clovsoft.license.domain.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Created by Jesse on 2014/9/29.
 */
public interface ProductMapper {

    @Select("select id, code, name, order_no as orderNo from product where id = #{id}")
    Product getProductById(Long id);

    @Select("select id, code, name, order_no as orderNo from product where code = #{code}")
    Product getProductByCode(String code);

    @Select("select id, code, name, order_no as orderNo from product order by order_no")
    List<Product> getProducts();

    @Insert("insert into product(code, name, order_no) values(#{code}, #{name}, #{orderNo})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertProduct(Product product);

    @Update("update product set code=#{code}, name=#{name}, order_no=#{orderNo} where id=#{id}")
    void updateProduct(Product product);

    @Delete("delete from product where id = #{id}")
    void deleteProduct(Long id);
}
