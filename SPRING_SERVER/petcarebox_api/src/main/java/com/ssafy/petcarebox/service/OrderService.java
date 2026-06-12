package com.ssafy.petcarebox.service;

import com.ssafy.petcarebox.domain.Order;
import com.ssafy.petcarebox.domain.OrderDetail;
import com.ssafy.petcarebox.domain.Product; // ✅ Product 도메인 import 필요
import com.ssafy.petcarebox.dto.CreateOrderRequest;
import com.ssafy.petcarebox.dto.CreateOrderResponse;
import com.ssafy.petcarebox.dto.UserOrderDetail;
import com.ssafy.petcarebox.mapper.OrderMapper;
import com.ssafy.petcarebox.mapper.ProductMapper; // ✅ ProductMapper import 필요
import com.ssafy.petcarebox.mapper.UserMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final FcmSendService fcmSendService;
    // ✅ [추가 1] 상품 이름을 찾기 위해 ProductMapper 연결
    private final ProductMapper productMapper;

    public OrderService(OrderMapper orderMapper, 
                        UserMapper userMapper, 
                        FcmSendService fcmSendService,
                        ProductMapper productMapper) { // ✅ 생성자 파라미터 추가
        this.orderMapper = orderMapper;
        this.userMapper = userMapper;
        this.fcmSendService = fcmSendService;
        this.productMapper = productMapper;        // ✅ 초기화
    }

    @Transactional
    public CreateOrderResponse create(CreateOrderRequest req) {
        long now = System.currentTimeMillis();

        // 1. 주문 생성
        Order order = new Order(req.getUserId(), req.getStoreId(), req.getOrderType(), now);
        orderMapper.insertOrder(order); 

        String firstProductName = ""; // 알림에 띄울 상품명

        List<CreateOrderRequest.Item> items = req.getItems();
        
        for (int i = 0; i < items.size(); i++) {
            CreateOrderRequest.Item item = items.get(i);
            
            // 상세 주문 저장
            OrderDetail detail = new OrderDetail(order.getOId(), item.getProductId(), item.getQuantity());
            orderMapper.insertOrderDetail(detail);
            
            // ✅ [수정] 첫 번째 상품인 경우, DB에서 진짜 이름을 찾아온다.
            if (i == 0) {
                Product p = productMapper.findById(item.getProductId());
                if (p != null) {
                    firstProductName = p.getName(); // 예: "사슴고기 져키 10봉"
                } else {
                    firstProductName = "상품정보없음";
                }
            }
        }
        
        // "사슴고기 져키 10봉 외 2건 주문이 완료되었습니다." 형식으로 조합
        String body = firstProductName + (items.size() > 1 ? " 외 " + (items.size()-1) + "건" : "");

        // 3. 스탬프 적립
        userMapper.updateStamp(req.getUserId(), 1); 

        // 4. 알림 발송
        try {
            fcmSendService.sendOrderComplete(req.getUserId(), order.getOId(), body);
        } catch (Exception e) {
            e.printStackTrace(); 
        }

        return new CreateOrderResponse(order.getOId());
    }

    public Map<String, Object> detail(long orderId) {
        Order order = orderMapper.findOrderById(orderId);
        if (order == null) throw new IllegalArgumentException("주문이 없습니다.");
        List<OrderDetail> items = orderMapper.findOrderDetails(orderId);
        Map<String, Object> res = new HashMap<>();
        res.put("order", order);
        res.put("items", items);
        return res;
    }
    
    // 이전에 수정했던 리스트 조회 (이미지 포함)
    public List<UserOrderDetail> listByUser(String userId) {
        return orderMapper.findUserOrderDetails(userId);
    }
}