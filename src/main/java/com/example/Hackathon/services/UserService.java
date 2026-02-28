package com.example.Hackathon.services;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.Hackathon.dto.UserDTO;
import com.example.Hackathon.entity.User;
import com.example.Hackathon.entity.UserRole;
import com.example.Hackathon.exception.ResourceNotFoundException;
import com.example.Hackathon.repository.UserRepository;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ModelMapper modelMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public UserDTO createUser(UserDTO userDTO) {
        // Check if username exists
        if (userRepository.existsByUsername(userDTO.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        // Check if email exists
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        // Only ADMIN can create users
        User currentUser = getCurrentUser();
        if (currentUser.getRole() != UserRole.ADMIN) {
            throw new RuntimeException("Only ADMIN can create users");
        }
        
        // Map DTO to entity
        User user = modelMapper.map(userDTO, User.class);
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setCreatedBy(currentUser);
        
        User savedUser = userRepository.save(user);
        return modelMapper.map(savedUser, UserDTO.class);
    }
    
    public List<UserDTO> getAllUsers() {
        User currentUser = getCurrentUser();
        List<User> users;
        
        if (currentUser.getRole() == UserRole.ADMIN) {
            users = userRepository.findAll();
        } else {
            // Non-admin users can only see active users
            users = userRepository.findAll().stream()
                    .filter(User::getIsActive)
                    .collect(Collectors.toList());
        }
        
        return users.stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .collect(Collectors.toList());
    }
    
    public List<UserDTO> getUsersByRole(UserRole role) {
        List<User> users = userRepository.findByRoleAndIsActive(role, true);
        return users.stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .collect(Collectors.toList());
    }
    
    public User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
    
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}