package com.shubhangi.inventorymanagement.service;

import com.shubhangi.inventorymanagement.dto.RegisterRequest;
import com.shubhangi.inventorymanagement.entity.Role;
import com.shubhangi.inventorymanagement.entity.User;
import com.shubhangi.inventorymanagement.repository.RoleRepository;
import com.shubhangi.inventorymanagement.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.shubhangi.inventorymanagement.exception.EmailAlreadyExistsException;
import com.shubhangi.inventorymanagement.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserService{

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
        UserRepository userRepository,
        RoleRepository roleRepository,
        PasswordEncoder passwordEncoder
    ){
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(RegisterRequest request){
        if(userRepository.existsByEmail(request.getEmail())){
            throw new EmailAlreadyExistsException("Email is already registered");
        }
        Role staffRole = roleRepository.findByName("STAFF").orElseThrow(() -> new ResourceNotFoundException("STAFF role not found"));

        User user= new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.getRoles().add(staffRole);

        return userRepository.save(user);
    }
}
