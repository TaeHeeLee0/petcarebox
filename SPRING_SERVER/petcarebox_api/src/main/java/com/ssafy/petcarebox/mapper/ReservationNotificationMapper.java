//package com.ssafy.petcarebox.mapper;
//
//import org.apache.ibatis.annotations.Mapper;
//import org.apache.ibatis.annotations.Param;
//
//import java.util.List;
//import java.util.Map;
//
//@Mapper
//public interface ReservationNotificationMapper {
//
//    int insertPlan(@Param("reservationId") Long reservationId,
//                   @Param("userId") String userId,
//                   @Param("sendAt") long sendAt,
//                   @Param("type") String type,
//                   @Param("createdAt") long createdAt,
//                   @Param("updatedAt") long updatedAt);
//
//    List<Map<String, Object>> selectDue(@Param("now") long now);
//
//    int markSent(@Param("id") Long id,
//                 @Param("sentAt") long sentAt,
//                 @Param("updatedAt") long updatedAt);
//
//    int markFailed(@Param("id") Long id,
//                   @Param("retryCount") int retryCount,
//                   @Param("lastError") String lastError,
//                   @Param("updatedAt") long updatedAt,
//                   @Param("status") String status);
//}
package com.ssafy.petcarebox.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ReservationNotificationMapper {

    int insertPlan(Map<String, Object> param);

    // ✅ XML에서 #{now} 쓰려면 @Param("now") 필요
    List<Map<String, Object>> selectDue(@Param("now") long now);

    int markSent(Map<String, Object> param);

    int markFailed(Map<String, Object> param);
}
