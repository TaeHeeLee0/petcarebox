package com.ssafy.petcarebox.service;

import com.ssafy.petcarebox.domain.Product;
import com.ssafy.petcarebox.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public List<Product> list() {
        return productMapper.findAll();
    }

    public Map<String, Object> detail(long productId) {
        Product p = productMapper.findById(productId);
        if (p == null) throw new IllegalArgumentException("상품이 없습니다.");

        long totalQty = productMapper.sumOrderedQty(productId);

        Map<String, Object> res = new HashMap<>();
        res.put("id", p.getId());
        res.put("name", p.getName());
        res.put("type", p.getType());
        res.put("price", p.getPrice());
        res.put("img", p.getImg());
        res.put("totalOrderedQty", totalQty);
        return res;
    }
}
