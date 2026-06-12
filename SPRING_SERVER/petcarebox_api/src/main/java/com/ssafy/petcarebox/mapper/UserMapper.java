package com.ssafy.petcarebox.mapper;

import com.ssafy.petcarebox.domain.Pet;
import com.ssafy.petcarebox.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    User findById(@Param("id") String id);

    int join(User user);

    int addPet(Pet pet);

    Pet findPetByOwnerId(@Param("ownerId") String ownerId);

    List<Pet> findPetsByOwnerId(@Param("ownerId") String ownerId);

    int updateStamp(@Param("id") String id, @Param("stamps") int stamps);

    int updatePet(Pet pet);

    int deletePet(@Param("id") long id);

    int updateFcmToken(@Param("userId") String userId,
                       @Param("fcmToken") String fcmToken,
                       @Param("updatedAt") long updatedAt);

    String selectFcmToken(@Param("userId") String userId);
}
