package com.ssafy.petcarebox.service;

import com.ssafy.petcarebox.mapper.ReservationNotificationMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ReservationNotificationScheduler {

    // ✅ 로그 변수 직접 선언 (Lombok @Slf4j 없이도 동작하도록)
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private final ReservationNotificationMapper mapper;
    private final FcmSendService fcmSendService;

    // 생성자 주입
    public ReservationNotificationScheduler(ReservationNotificationMapper mapper,
                                            FcmSendService fcmSendService) {
        this.mapper = mapper;
        this.fcmSendService = fcmSendService;
    }

    // ✅ 1분마다 실행 (예약 알림 체크)
    @Scheduled(fixedDelay = 60_000)
    public void run() {
        long now = System.currentTimeMillis();

        // 1. 발송 시간이 된(PENDING 상태인) 알림 조회
        List<Map<String, Object>> due = mapper.selectDue(now);
        if (due == null || due.isEmpty()) return;

        log.info(">>> 예약 알림 스케줄러: 발송할 건수 = {}", due.size());

        for (Map<String, Object> row : due) {
            long id = ((Number) row.get("id")).longValue();
            String userId = (String) row.get("user_id");
            String type = (String) row.get("type");
            int retryCount = ((Number) row.get("retry_count")).intValue();

            try {
                // 2. 메시지 구성 및 전송
                String title = "예약 알림";
                String body = getMessageBody(type); // 아래 헬퍼 메소드 사용

                // FCM 전송 (알림판 저장 포함)
                fcmSendService.sendToUser(userId, title, body);

                // 3. 성공 처리 (상태 SENT로 변경)
                Map<String, Object> p = new HashMap<>();
                p.put("id", id);
                p.put("sentAt", now);
                p.put("updatedAt", now);
                mapper.markSent(p);
                
                log.info(">>> 알림 발송 성공: user={}, type={}", userId, type);

            } catch (Exception e) {
                // 4. 실패 처리 (재시도 횟수 증가)
                log.error(">>> 알림 발송 실패: id={}, error={}", id, e.getMessage());
                
                int nextRetry = retryCount + 1;
                Map<String, Object> p = new HashMap<>();
                p.put("id", id);
                p.put("retryCount", nextRetry);
                p.put("lastError", e.getMessage());
                p.put("updatedAt", now);
                // 3회 이상 실패 시 DEAD 처리
                p.put("status", nextRetry >= 3 ? "DEAD" : "PENDING");
                
                mapper.markFailed(p);
            }
        }
    }

    // 알림 타입에 따른 메시지 문구
    private String getMessageBody(String type) {
        if ("H-4".equals(type)) return "예약 시간 4시간 전입니다. 잊지 않으셨죠?";
        if ("H-3".equals(type)) return "예약 시간 3시간 전입니다. 준비해 주세요.";
        if ("H-1".equals(type)) return "예약 시간 1시간 전입니다. 병원으로 출발하세요!";
        return "예약 시간이 다가오고 있습니다.";
    }
}