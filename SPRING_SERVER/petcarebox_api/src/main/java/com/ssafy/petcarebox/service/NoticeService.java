package com.ssafy.petcarebox.service;

import com.ssafy.petcarebox.mapper.NoticeMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class NoticeService {

    private final NoticeMapper noticeMapper;

    public NoticeService(NoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    public void save(String userId, String title, String body, String type) {
        long now = System.currentTimeMillis();
        noticeMapper.insertNotice(userId, title, body, type, now);
    }

    public List<Map<String, Object>> list(String userId, int page, int size) {
        int offset = Math.max(0, page) * Math.max(1, size);
        return noticeMapper.selectNotices(userId, Math.max(1, size), offset);
    }

    public void markRead(String userId, Long id) {
        noticeMapper.markRead(id, userId);
    }

    public void delete(String userId, Long id) {
        noticeMapper.softDelete(id, userId);
    }
}
