package com.ssafy.petcarebox.controller;

import com.ssafy.petcarebox.dto.JoinRequest; // <--- UserDto 대신 JoinRequest 사용
import com.ssafy.petcarebox.dto.LoginRequest;
import com.ssafy.petcarebox.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/join")
    // UserDto나 User 대신, 실제 존재하는 JoinRequest를 사용합니다.
    public ResponseEntity<Boolean> join(@RequestBody JoinRequest request) {
        
        // AuthService의 join 메소드가 JoinRequest를 받도록 되어 있어야 합니다.
        boolean result = authService.join(request);
        
        if(result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.ok(false);
        }
    }

    @PostMapping("/login")
    public Object login(@RequestBody @Valid LoginRequest req) {
        return authService.login(req);
    }

    @GetMapping("/check")
    public boolean checkId(@RequestParam("id") String id) {
        return authService.isAvailableId(id);
    }
}