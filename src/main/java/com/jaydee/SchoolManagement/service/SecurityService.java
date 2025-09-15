package com.jaydee.SchoolManagement.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.jaydee.SchoolManagement.entity.User;

@Service
public class SecurityService {
    
    public boolean isCurrentUser(Long userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof User)) {
            return false;
        }
        
        User currentUser = (User) principal;
        return currentUser.getUserId().equals(userId);
    }
}
