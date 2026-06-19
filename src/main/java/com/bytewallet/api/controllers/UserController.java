package com.bytewallet.api.controllers;

import com.bytewallet.api.dtos.UserRequestDTO;
import com.bytewallet.api.dtos.UserResponseDTO;
import com.bytewallet.api.models.User;
import com.bytewallet.api.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO createUser(@Valid @RequestBody UserRequestDTO dto) {
        User user = userService.createUser(dto);
        return new UserResponseDTO(user);
    }

    @GetMapping
    public List<UserResponseDTO> findAll() {
        return userService.findAll().stream()
                .map(UserResponseDTO::new)
                .toList();
    }

    @GetMapping("/{id}")
    public UserResponseDTO findById(@PathVariable Long id) {
        return new UserResponseDTO(userService.findById(id));
    }
}
