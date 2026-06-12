package com.ssafy.petcarebox.mapper;

import com.ssafy.petcarebox.domain.Reservation;
import com.ssafy.petcarebox.domain.ReservationItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ReservationMapper {

    int insertReservation(Reservation reservation);

    int insertReservationItem(ReservationItem item);

    Reservation findBookedReservation(@Param("userId") String userId,
                                      @Param("storeId") Long storeId);

    List<ReservationItem> findReservationItems(@Param("reservationId") Long reservationId);

    int updateReservationStatus(@Param("id") Long id,
                               @Param("status") String status);

    int deleteReservation(@Param("id") Long id);
    
    List<Reservation> findReservationsByUserId(@Param("userId") String userId);
   
}
