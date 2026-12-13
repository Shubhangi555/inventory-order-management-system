
package com.shubhangi.inventorymanagement.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class AuthorizationTestController {

    @GetMapping("/staff")
    public String staffAccess() {
        return "Access granted to ADMIN and STAFF";
    }

    @GetMapping("/admin")
    public String adminAccess() {
        return "Access granted to ADMIN";
    }
}
