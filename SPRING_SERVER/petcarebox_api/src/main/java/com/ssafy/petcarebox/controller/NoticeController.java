package com.ssafy.petcarebox.controller;

import com.ssafy.petcarebox.service.NoticeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {

    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    // 목록 조회
    @GetMapping
    public List<Map<String, Object>> list(@RequestParam String userId,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "20") int size) {
        return noticeService.list(userId, page, size);
    }

    // 읽음 처리
    @PostMapping("/{id}/read")
    public void read(@PathVariable Long id, @RequestParam String userId) {
        noticeService.markRead(userId, id);
    }

    // 삭제(소프트)
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, @RequestParam String userId) {
        noticeService.delete(userId, id);
    }
}
