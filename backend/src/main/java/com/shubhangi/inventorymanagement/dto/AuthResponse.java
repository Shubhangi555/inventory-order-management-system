package com.shubhangi.inventorymanagement.dto;

import java.util.Set;

public class AuthResponse{

    private String token;
    private Long userId;
    private String fullName;
    private String email;
    private Set<String> roles;

    public AuthResponse(){

    }

    public AuthResponse(String token, Long userId, String fullName, String email, Set<String> roles){
        this.token = token;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.roles = roles;
    }

    public String getToken(){
        return token;
    }

    public String getFullName(){
        return fullName;
    }

    public Long getUserId(){
        return userId;
    }

    public String getEmail(){
        return email;
    }

    public Set<String> getRoles(){
        return roles;
    }
}