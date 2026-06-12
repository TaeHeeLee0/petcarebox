package com.ssafy.petcarebox.controller;

import com.ssafy.petcarebox.domain.Store;
import com.ssafy.petcarebox.service.StoreService;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stores")
public class StoreController {
    
    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping
    public List<Store> getStores(@RequestParam(name = "type", required = false) String type) {
        if (type == null || type.isBlank()) {
            return storeService.getStores();
        }
        return storeService.getStoresByType(type);
    }

}