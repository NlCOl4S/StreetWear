package com.streetwear.backend.controller;

import com.streetwear.backend.dto.user.UserRequestDTO;
import com.streetwear.backend.dto.user.UserResponseDTO;
import com.streetwear.backend.dto.user.UserUpdateDTO;
import com.streetwear.backend.entity.User;
import com.streetwear.backend.mapper.UserMapper;
import com.streetwear.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/users")
@AllArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{cedula}")
    public ResponseEntity<UserResponseDTO> getUserByCedula(@PathVariable String cedula) {
        User user = userService.getUserByCedula(cedula);

        return ResponseEntity.ok(UserMapper.toResponseDTO(user));

    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getUserByAuth0Sub(@AuthenticationPrincipal Jwt jwt) {

        String auth0Sub = jwt.getSubject();

        User user = userService.getUserByAuth0Sub(auth0Sub);
        return ResponseEntity.ok(UserMapper.toResponseDTO(user));

    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> addUser(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UserRequestDTO userRequestDTO) {

        String auth0Sub = jwt.getSubject();

        User user = UserMapper.toEntity(userRequestDTO);
        User savedUser = userService.addUser(user, auth0Sub);
        UserResponseDTO userResponseDTO = UserMapper.toResponseDTO(savedUser);

        return new ResponseEntity<>(userResponseDTO, HttpStatus.CREATED);

    }

    @PutMapping("/me")
    public ResponseEntity<UserResponseDTO> updateUser(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UserUpdateDTO request) {
        User user = userService.updateUser(jwt.getSubject(), request);

        return ResponseEntity.ok(UserMapper.toResponseDTO(user));
    }
}
