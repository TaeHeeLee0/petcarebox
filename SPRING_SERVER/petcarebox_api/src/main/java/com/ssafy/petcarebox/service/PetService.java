package com.ssafy.petcarebox.service;

import com.ssafy.petcarebox.domain.Pet;
import com.ssafy.petcarebox.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PetService {

    private final UserMapper userMapper;

    public PetService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public List<Pet> getPets(String ownerId) {
        return userMapper.findPetsByOwnerId(ownerId);
    }

    public void addPet(Pet pet) {
        userMapper.addPet(pet);
    }
    
    public void updatePet(Pet pet) {
        userMapper.updatePet(pet);
    }

    public void deletePet(int id) {
        userMapper.deletePet(id);
    }
}
