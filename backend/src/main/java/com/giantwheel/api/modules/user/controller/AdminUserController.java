package com.giantwheel.api.modules.user.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.giantwheel.api.modules.user.entity.User;
import com.giantwheel.api.modules.user.repository.UserRepository;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;

    public AdminUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Only these fields are sent, never the password hash
    public record UserRow(Long id, String name, String email,
                          String phone, String role, String status) {
    }

    @GetMapping
    public List<UserRow> getUsers() {
        return userRepository.findAll(Sort.by("id"))
                .stream()
                .map(this::toRow)
                .toList();
    }

    private UserRow toRow(User user) {
        return new UserRow(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().name(),
                user.getStatus().name()
        );
    }
}