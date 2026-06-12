// src/main/java/com/ssafy/petcarebox/controller/PetController.java
package com.ssafy.petcarebox.controller;

import com.ssafy.petcarebox.domain.Pet;
import com.ssafy.petcarebox.service.PetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pet")
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    // ✅ 목록 조회
    @GetMapping("/{ownerId}")
    public ResponseEntity<List<Pet>> getPets(@PathVariable("ownerId") String ownerId) {
        return ResponseEntity.ok(petService.getPets(ownerId));
    }

    // ✅ 반려동물 추가
    @PostMapping
    public ResponseEntity<Void> addPet(@RequestBody Pet pet) {
        if (pet.getOwnerId() == null || pet.getOwnerId().isEmpty()) return ResponseEntity.badRequest().build();
        if (pet.getName() == null || pet.getName().isEmpty()) return ResponseEntity.badRequest().build();

        petService.addPet(pet);
        return ResponseEntity.ok().build();
    }
    
    // ✅ 정보 수정 (PUT)
    @PutMapping
    public ResponseEntity<Void> updatePet(@RequestBody Pet pet) {
        petService.updatePet(pet);
        return ResponseEntity.ok().build();
    }

    // ✅ 삭제 (DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable("id") int id) {
        petService.deletePet(id);
        return ResponseEntity.ok().build();
    }
}

