package com.acitivity.userservice.controller;

import com.acitivity.userservice.models.UserEntity;
import com.acitivity.userservice.models.UserResponse;
import com.acitivity.userservice.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private  final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserEntity> getUserById(@PathVariable("id") String id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping("/create")
    public ResponseEntity<UserResponse> createUser(@RequestBody UserEntity user) {
        UserEntity createdUser = userService.createUser(user);
        UserResponse userResponse = new UserResponse();
        userResponse.setId(createdUser.getId());
        userResponse.setKeycloakId(createdUser.getKeycloakId());
        userResponse.setEmail(createdUser.getEmail());
        userResponse.setName(createdUser.getName());
        userResponse.setCreatedAt(createdUser.getCreatedAt());
        userResponse.setUpdatedAt(createdUser.getUpdatedAt());


        return ResponseEntity.ok(userResponse);
    }

    @GetMapping("/{id}/validate")
    public ResponseEntity<Boolean> validateUser(@PathVariable("id") String id) {
        // This will throw an exception if the user does not exist
        return ResponseEntity.ok(userService.existsByKeycloakId(id));
    }

}
