package com.ssafy.petcarebox.mapper;

import com.ssafy.petcarebox.domain.Store;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface StoreMapper {
    List<Store> findAll();
    
    // 추가 - 병원예약
    List<Store> findByType(@Param("type") String type);

	Store findById(Long storeId);
}