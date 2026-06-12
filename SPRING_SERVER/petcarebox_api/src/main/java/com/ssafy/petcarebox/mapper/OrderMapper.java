package com.ssafy.petcarebox.mapper;

import com.ssafy.petcarebox.domain.Order;
import com.ssafy.petcarebox.domain.OrderDetail;
import com.ssafy.petcarebox.dto.UserOrderDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderMapper {
    int insertOrder(Order order);
    int insertOrderDetail(OrderDetail detail);

    List<Order> findOrdersByUserId(@Param("userId") String userId);
    Order findOrderById(@Param("orderId") long orderId);
    List<OrderDetail> findOrderDetails(@Param("orderId") long orderId);
    List<UserOrderDetail> findUserOrderDetails(@Param("userId") String userId);

    // (너가 새로 만든 조인 버전 유지하고 싶으면 이것도 추가 가능)
    List<UserOrderDetail> findOrderDetailsWithProduct(@Param("orderId") int orderId);
}

//@Mapper
//public interface OrderMapper {
//
//    int insertOrder(Order order);
//
//    int insertOrderDetail(OrderDetail detail);
//
//    List<Order> findOrdersByUser(@Param("userId") String userId);
//
//    List<UserOrderDetail> findOrderDetailsWithProduct(@Param("orderId") int orderId);
//}
