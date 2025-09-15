package com.jaydee.SchoolManagement.service;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.jaydee.SchoolManagement.dto.UserRequestDTO;
import com.jaydee.SchoolManagement.dto.UserResponseDTO;
import com.jaydee.SchoolManagement.entity.UserRole;
import com.jaydee.SchoolManagement.entity.UserStatus;
import com.jaydee.SchoolManagement.util.PageResponse;

public interface UserService extends UserDetailsService {
    UserResponseDTO createUser(UserRequestDTO requestDTO);
    UserResponseDTO updateUser(Long userId, UserRequestDTO requestDTO);
    void deleteUser(Long userId);
    UserResponseDTO getUserById(Long userId);
    UserResponseDTO getUserByUsername(String username);
    PageResponse<UserResponseDTO> getAllUsers(Pageable pageable);
    List<UserResponseDTO> getUsersByRole(UserRole role);
    List<UserResponseDTO> getUsersByStatus(UserStatus status);
    void changeUserStatus(Long userId, UserStatus status);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
