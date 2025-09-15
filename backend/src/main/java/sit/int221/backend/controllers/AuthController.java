package sit.int221.backend.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sit.int221.backend.dtos.UserRegistrationRequest;
import sit.int221.backend.dtos.UserRegistrationResponse;
import sit.int221.backend.dtos.UserResponseDto;
import sit.int221.backend.exceptions.InvalidVerificationTokenException;
import sit.int221.backend.services.UserService;

@RestController
@RequestMapping("/itb-mshop")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping(value = "/v2/auth/register", produces = "application/hal+json")
    public ResponseEntity<UserRegistrationResponse> registerUser(@Valid @ModelAttribute UserRegistrationRequest request) {
        UserRegistrationResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping(value = "/v2/auth/verify-email", produces = "application/hal+json")
    public ResponseEntity<UserResponseDto> verifyEmailGet(@RequestParam String token) {
        UserResponseDto response = userService.verifyEmail(token);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping(value = "/v2/auth/verify-email", produces = "application/hal+json")
    public ResponseEntity<UserResponseDto> verifyEmailPost(@RequestParam String token) {
        UserResponseDto response = userService.verifyEmail(token);
        return ResponseEntity.ok(response);
    }
    
}
