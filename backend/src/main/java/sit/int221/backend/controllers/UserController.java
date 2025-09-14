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
import sit.int221.backend.dtos.LoginRequest;
import sit.int221.backend.dtos.LoginResponse;
import sit.int221.backend.dtos.AuthenticationErrorResponse;
import sit.int221.backend.dtos.AccountNotActivatedErrorResponse;
import sit.int221.backend.exceptions.AccountNotActivatedException;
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
    
    @PostMapping(value = "/v2/users/authentications", produces = "application/json")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.loginUser(request.getEmail(), request.getPassword());
            if (response != null) {
                return ResponseEntity.ok(response); // 200 OK with tokens
            } else {
                // Return 401 Unauthorized with proper error response format
                AuthenticationErrorResponse errorResponse = new AuthenticationErrorResponse(
                    401,
                    "Unauthorized",
                    "Email or Password is incorrect.",
                    "/itb-mshop/v2/users/authentications"
                );
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
        } catch (AccountNotActivatedException e) {
            // Return 403 Forbidden for inactive accounts
            AccountNotActivatedErrorResponse errorResponse = new AccountNotActivatedErrorResponse(
                403,
                "Forbidden",
                "You need to activate your account before signing in.",
                "/itb-mshop/v2/users/authentications"
            );
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
        }
    }

}

