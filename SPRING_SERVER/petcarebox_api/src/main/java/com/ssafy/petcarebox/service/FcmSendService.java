package com.ssafy.petcarebox.service;

import com.google.firebase.messaging.*;
import com.ssafy.petcarebox.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class FcmSendService {

    private final UserMapper userMapper;
    private final NoticeService noticeService; // ✅ 알림판(공지) DB 저장

    public FcmSendService(UserMapper userMapper, NoticeService noticeService) {
        this.userMapper = userMapper;
        this.noticeService = noticeService;
    }

    private String getTokenOrThrow(String userId) {
        String token = userMapper.selectFcmToken(userId);
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("FCM token missing for userId=" + userId);
        }
        return token;
    }

    /**
     * ✅ Scheduler에서 쓰는 "일반 알림" 전송용 메서드
     * - DB(t_notice)에 먼저 저장 -> 앱 알림판에 쌓임
     * - FCM 푸시 전송
     */
    public void sendToUser(String userId, String title, String body) throws Exception {
        // 1) 알림판 저장
        noticeService.save(userId, title, body, "RESERVATION");

        // 2) FCM 전송
        Message msg = Message.builder()
                .setToken(getTokenOrThrow(userId))
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build()
                )
                .putData("type", "NOTICE")
                .setAndroidConfig(AndroidConfig.builder()
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .build()
                )
                .build();

        FirebaseMessaging.getInstance().send(msg);
    }

    public void sendReservationReminder(String userId, Long reservationId, String remindType) throws Exception {
        String title = "예약 알림";
        String body = switch (remindType) {
            case "THREE_HOURS" -> "예약 3시간 전입니다.";
            case "TWO_HOURS"   -> "예약 2시간 전입니다.";
            case "ONE_HOUR"    -> "예약 1시간 전입니다.";
            default            -> "예약 알림입니다.";
        };

        // ✅ 1) DB 저장
        noticeService.save(userId, title, body, "RESERVATION");

        Message msg = Message.builder()
                .setToken(getTokenOrThrow(userId))
                .setNotification(Notification.builder().setTitle(title).setBody(body).build())
                .putData("type", "RESERVATION_REMINDER")
                .putData("reservationId", String.valueOf(reservationId))
                .putData("remindType", remindType)
                .setAndroidConfig(AndroidConfig.builder().setPriority(AndroidConfig.Priority.HIGH).build())
                .build();

        FirebaseMessaging.getInstance().send(msg);
    }

    public void sendOrderComplete(String userId, Long orderId, String productName) throws Exception {
        String title = "주문 완료";
        String body = productName + " 주문이 완료되었습니다.";

        noticeService.save(userId, title, body, "ORDER");

        Message msg = Message.builder()
                .setToken(getTokenOrThrow(userId))
                .setNotification(Notification.builder().setTitle(title).setBody(body).build())
                .putData("type", "ORDER_COMPLETE")
                .putData("orderId", String.valueOf(orderId))
                .setAndroidConfig(AndroidConfig.builder().setPriority(AndroidConfig.Priority.HIGH).build())
                .build();

        FirebaseMessaging.getInstance().send(msg);
    }
}
