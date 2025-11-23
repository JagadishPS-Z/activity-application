package com.acitivity.userservice.service;

import com.acitivity.userservice.models.UserEntity;
import com.acitivity.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    public final UserRepository userRepository;

    public UserEntity getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User Not Found"));
    }

    public UserEntity createUser(UserEntity user) {
        if(userRepository.existsByEmail(user.getEmail())){
            throw new RuntimeException("User with this email already exists");
        }
        return userRepository.save(user);
    }

    public boolean existsById(String id) {
        return userRepository.existsById(id);
    }

    public boolean existsByKeycloakId(String keycloakId) {
        return userRepository.existsByKeycloakId(keycloakId);
    }
}
