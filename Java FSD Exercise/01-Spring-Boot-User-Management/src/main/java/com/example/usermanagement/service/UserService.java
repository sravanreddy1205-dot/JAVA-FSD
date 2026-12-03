package com.example.usermanagement.service;

import com.example.usermanagement.dto.UserRequest;
import com.example.usermanagement.dto.UserResponse;
import com.example.usermanagement.exception.DuplicateResourceException;
import com.example.usermanagement.exception.ResourceNotFoundException;
import com.example.usermanagement.model.User;
import com.example.usermanagement.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse createUser(UserRequest request) {
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("A user with this email already exists");
        }

        User user = new User(null, clean(request.getName()), email, cleanNullable(request.getPhone()));
        return toResponse(userRepository.save(user));
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UserResponse getUserById(String id) {
        return toResponse(findUser(id));
    }

    public UserResponse updateUser(String id, UserRequest request) {
        User user = findUser(id);
        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateResourceException("Another user with this email already exists");
        }

        user.setName(clean(request.getName()));
        user.setEmail(email);
        user.setPhone(cleanNullable(request.getPhone()));
        return toResponse(userRepository.save(user));
    }

    public void deleteUser(String id) {
        User user = findUser(id);
        userRepository.delete(user);
    }

    private User findUser(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String clean(String value) {
        return value.trim();
    }

    private String cleanNullable(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
