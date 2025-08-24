package com.examly.springapp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

        @GetMapping("/data")
    public ResponseEntity<String> getAdminData() {
        return ResponseEntity.ok("This is protected admin-only data.");
    }
}
