package sit.int221.backend.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.ModelAttribute;
import sit.int221.backend.dtos.UserRegistrationRequest;
import sit.int221.backend.dtos.UserRegistrationResponse;
import sit.int221.backend.dtos.UserResponseDto;
import sit.int221.backend.services.UserService;

@RestController
@RequestMapping("/itb-mshop")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping(value = "/v2/users/register", produces = "application/json")
    public ResponseEntity<UserRegistrationResponse> registerUser(@Valid @ModelAttribute UserRegistrationRequest request) {
        UserRegistrationResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping(value = "/v2/users/verify-email", produces = "application/json")
    public ResponseEntity<UserResponseDto> verifyEmail(@RequestParam String token) {
        UserResponseDto response = userService.verifyEmail(token);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping(value = "/v2/users/resend-verification", produces = "application/json")
    public ResponseEntity<UserResponseDto> resendVerificationEmail(@RequestParam String email) {
        UserResponseDto response = userService.resendVerificationEmail(email);
        return ResponseEntity.ok(response);
    }
}

