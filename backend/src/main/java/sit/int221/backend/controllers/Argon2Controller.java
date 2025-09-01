package sit.int221.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sit.int221.backend.services.Argon2PasswordService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/argon2")
public class Argon2Controller {
    
    @Autowired
    private Argon2PasswordService argon2PasswordService;
    
    /**
     * Encode a plain password to Argon2 format
     */
    @PostMapping("/encode")
    public ResponseEntity<Map<String, String>> encodePassword(@RequestParam String password) {
        try {
            String argon2Hash = argon2PasswordService.encodePassword(password);
            
            Map<String, String> response = new HashMap<>();
            response.put("plainPassword", password);
            response.put("argon2Hash", argon2Hash);
            response.put("message", "Password encoded successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to encode password: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
    
    /**
     * Verify if a plain password matches an Argon2 hash
     */
    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyPassword(
            @RequestParam String password,
            @RequestParam String argon2Hash) {
        try {
            boolean matches = argon2PasswordService.verifyPassword(password, argon2Hash);
            
            Map<String, Object> response = new HashMap<>();
            response.put("matches", matches);
            response.put("message", matches ? "Password matches" : "Password does not match");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to verify password: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
    
    /**
     * Update user password to Argon2 format
     */
    @PostMapping("/update-user/{userId}")
    public ResponseEntity<Map<String, String>> updateUserPassword(
            @PathVariable Integer userId,
            @RequestParam String newPassword) {
        try {
            argon2PasswordService.updateUserPassword(userId, newPassword);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "User password updated to Argon2 successfully");
            response.put("userId", userId.toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to update user password: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
    
    /**
     * Create a new user with Argon2 password
     */
    @PostMapping("/create-user")
    public ResponseEntity<Map<String, Object>> createUser(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String nickname,
            @RequestParam String fullName) {
        try {
            var user = argon2PasswordService.createUserWithArgon2Password(email, password, nickname, fullName);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User created with Argon2 password successfully");
            response.put("userId", user.getId());
            response.put("email", user.getEmail());
            response.put("nickname", user.getNickName());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to create user: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}
