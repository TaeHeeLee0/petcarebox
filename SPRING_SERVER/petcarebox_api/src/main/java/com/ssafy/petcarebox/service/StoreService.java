package com.ssafy.petcarebox.service;

import com.ssafy.petcarebox.domain.Store;
import com.ssafy.petcarebox.mapper.StoreMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StoreService {
    private final StoreMapper storeMapper;

    public StoreService(StoreMapper storeMapper) {
        this.storeMapper = storeMapper;
    }

    public List<Store> getStores() {
        return storeMapper.findAll();
    }
    
 // 병원예약 추가
    public List<Store> getStoresByType(String type) {
        return storeMapper.findByType(type);
    }
}