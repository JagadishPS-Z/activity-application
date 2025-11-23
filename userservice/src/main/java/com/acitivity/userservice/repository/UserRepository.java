package com.acitivity.userservice.repository;

import com.acitivity.userservice.models.UserEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.ResponseBody;

@Repository
public interface UserRepository extends MongoRepository<UserEntity,String> {

    boolean existsByKeycloakId(String keycloakId);

    boolean existsByEmail(String email);
}
