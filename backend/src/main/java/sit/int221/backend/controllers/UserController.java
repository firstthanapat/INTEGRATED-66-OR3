package sit.int221.backend.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import sit.int221.backend.dtos.profiles.UserProfileResponse;
import sit.int221.backend.dtos.profiles.UserProfileUpdateRequest;
import sit.int221.backend.dtos.AuthenticationErrorResponse;
import sit.int221.backend.dtos.AccountNotActivatedErrorResponse;
import sit.int221.backend.dtos.UserResponseDto;
import sit.int221.backend.exceptions.AccountNotActivatedException;
import sit.int221.backend.services.UserService;
import sit.int221.backend.utils.JwtUtil;

@RestController
@RequestMapping("/itb-mshop")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping(value = "/v2/users/{id}", produces = "application/json")
    public ResponseEntity<?> getProfile(@PathVariable Integer id, 
                                      @RequestHeader(value = "Authorization", required = false) String authorization,
                                      @CookieValue(value = "access_token", required = false) String accessToken) {
        try {
            String token = null;
            
            // Try to get token from Authorization header first (for backward compatibility)
            if (authorization != null && authorization.startsWith("Bearer ")) {
                token = authorization.replace("Bearer ", "");
            }
            // If no Authorization header, try to get from cookie
            else if (accessToken != null && !accessToken.isEmpty()) {
                token = accessToken;
            }
            
            if (token == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    new AuthenticationErrorResponse(401, "Unauthorized", "No access token provided", "/itb-mshop/v2/users/" + id)
                );
            }
            
            UserProfileResponse profile = userService.getUserProfile(id, token);
            return ResponseEntity.ok(profile);
        } catch (AccountNotActivatedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                new AccountNotActivatedErrorResponse(403, "Forbidden", "User is not active", "/itb-mshop/v2/users/" + id)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                new AuthenticationErrorResponse(401, "Unauthorized", "User not found, Invalid Token", "/itb-mshop/v2/users/" + id)
            );
        }
    }

    @PutMapping(value = "/v2/users/{id}", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateProfile(@PathVariable Integer id,
                                           @Valid @RequestBody UserProfileUpdateRequest body,
                                           @RequestHeader(value = "Authorization", required = false) String authorization,
                                           @CookieValue(value = "access_token", required = false) String accessToken) {
        try {
            String token = null;
            
            // Try to get token from Authorization header first (for backward compatibility)
            if (authorization != null && authorization.startsWith("Bearer ")) {
                token = authorization.replace("Bearer ", "");
            }
            // If no Authorization header, try to get from cookie
            else if (accessToken != null && !accessToken.isEmpty()) {
                token = accessToken;
            }
            
            if (token == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    new AuthenticationErrorResponse(401, "Unauthorized", "No access token provided", "/itb-mshop/v2/users/" + id)
                );
            }
            
            UserProfileResponse updated = userService.updateUserProfile(id, token, body);
            return ResponseEntity.ok(updated);
        } catch (AccountNotActivatedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                new AccountNotActivatedErrorResponse(403, "Forbidden", "User is not active", "/itb-mshop/v2/users/" + id)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                new AuthenticationErrorResponse(401, "Unauthorized", "User not found, Invalid Token", "/itb-mshop/v2/users/" + id)
            );
        }
    }
    

}

