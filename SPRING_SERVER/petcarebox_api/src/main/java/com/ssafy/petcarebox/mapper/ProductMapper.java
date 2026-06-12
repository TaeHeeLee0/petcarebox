package com.ssafy.petcarebox.mapper;

import com.ssafy.petcarebox.domain.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductMapper {
    List<Product> findAll();
    Product findById(@Param("id") long id);
    long sumOrderedQty(@Param("productId") long productId);
}
