package com.ssafy.petcarebox.service;

import com.ssafy.petcarebox.domain.Pet;
import com.ssafy.petcarebox.domain.User;
import com.ssafy.petcarebox.dto.JoinRequest;
import com.ssafy.petcarebox.dto.LoginRequest;
import com.ssafy.petcarebox.dto.LoginResponse;
import com.ssafy.petcarebox.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserMapper userMapper;

    public AuthService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

 // [Server] AuthService.java
    public LoginResponse login(LoginRequest req) {
        User user = userMapper.findById(req.getId());
        if (user == null || !user.getPass().equals(req.getPass())) {
            throw new IllegalArgumentException("아이디/비번 불일치");
        }
        
        // 펫 정보 조회
        Pet pet = userMapper.findPetByOwnerId(user.getId());
        String pName = (pet != null) ? pet.getName() : "";
        String pType = (pet != null) ? pet.getType() : "dog";
        
        // ✅ [빠진 부분] 특이사항 가져오기
        String pHealthIssue = (pet != null && pet.getHealthIssue() != null) ? pet.getHealthIssue() : "";

        // ✅ [수정] 리턴값에 pHealthIssue 추가 (LoginResponse 생성자도 고쳐야 함!)
        return new LoginResponse(
            user.getId(), 
            user.getName(), 
            user.getStamps(), 
            pName, 
            pType, 
            pHealthIssue // <-- 이 부분이 빠져있습니다!
        );
    }

 // [회원가입] 유저 + 펫 정보 저장
    @Transactional
    public boolean join(JoinRequest req) {
        User user = new User(req.getId(), req.getName(), req.getPass(), 0);
        userMapper.join(user);

        // 펫 정보가 있으면 저장
        if (req.getPetName() != null && !req.getPetName().isEmpty()) {
            
            // ✅ [수정] 특이사항이 null이면 빈 문자열로 처리
            String healthIssue = (req.getPetHealthIssue() != null) ? req.getPetHealthIssue() : "";

            Pet pet = new Pet(
                req.getId(),
                req.getPetName(),
                req.getPetType(),
                req.getPetBreed(),
                req.getPetAge(),
                req.getPetWeight(),
                healthIssue // ✅ [추가] 이 부분이 빠져있었습니다!
            );
            userMapper.addPet(pet);
        }

        return true;
    }
    
    public boolean isAvailableId(String id) {
        User user = userMapper.findById(id);
        return user == null; // 유저가 없으면 사용 가능
    }
}