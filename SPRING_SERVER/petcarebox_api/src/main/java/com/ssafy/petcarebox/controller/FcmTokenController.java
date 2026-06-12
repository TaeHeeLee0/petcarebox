package com.ssafy.petcarebox.controller;

import com.ssafy.petcarebox.dto.FcmTokenUpsertRequest;
import com.ssafy.petcarebox.mapper.UserMapper;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class FcmTokenController {

    private final UserMapper userMapper;

    public FcmTokenController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @PostMapping("/fcm-token")
    public void upsertToken(@RequestBody FcmTokenUpsertRequest req) {
        long now = System.currentTimeMillis();
        userMapper.updateFcmToken(req.getUserId(), req.getFcmToken(), now);
    }
}
