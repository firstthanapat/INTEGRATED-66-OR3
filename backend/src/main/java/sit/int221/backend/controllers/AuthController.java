package sit.int221.backend.controllers;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sit.int221.backend.dtos.AccessTokenResponse;
import sit.int221.backend.dtos.AuthenticationErrorResponse;
import sit.int221.backend.dtos.LoginRequest;
import sit.int221.backend.dtos.LoginResponse;
import sit.int221.backend.dtos.UserRegistrationRequest;
import sit.int221.backend.dtos.UserRegistrationResponse;
import sit.int221.backend.dtos.UserResponseDto;
import sit.int221.backend.exceptions.AccountNotActivatedException;
import sit.int221.backend.services.UserService;
import sit.int221.backend.utils.JwtUtil;

@RestController
@RequestMapping("/itb-mshop")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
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
    
    @PostMapping(value = "/v2/auth/login", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        try {
            if (request.getEmail() == null || request.getPassword() == null || request.getEmail().isEmpty() || request.getPassword().isEmpty()) {
                AuthenticationErrorResponse err = new AuthenticationErrorResponse(
                    400,
                    "Bad Request",
                    "Missing email/password",
                    "/itb-mshop/v2/auth/login"
                );
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
            }
            LoginResponse login = userService.loginUser(request.getEmail(), request.getPassword());
            if (login == null) {
                AuthenticationErrorResponse err = new AuthenticationErrorResponse(
                    401,
                    "Unauthorized",
                    "Invalid email/password",
                    "/itb-mshop/v2/auth/login"
                );
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(err);
            }
           // Set refresh token cookie with SameSite=Strict
            String refreshCookie = String.format(
                "refresh_token=%s; Path=/or3/itb-mshop/v2/auth; Max-Age=%d; HttpOnly; Secure; SameSite=Strict",
                login.getRefresh_token(), 24 * 60 * 60
            );
            response.addHeader("Set-Cookie", refreshCookie);
            
            return ResponseEntity.ok(new AccessTokenResponse(login.getAccess_token()));
        } catch (AccountNotActivatedException e) {
            AuthenticationErrorResponse err = new AuthenticationErrorResponse(
                403,
                "Forbidden",
                "Account is not active yet",
                "/itb-mshop/v2/auth/login"
            );
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(err);
        }
    }
    
    @PostMapping(value = "/v2/auth/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        // Clear refresh token cookie
        Cookie refreshCookie = new Cookie("refresh_token", "");
        refreshCookie.setHttpOnly(true);
        refreshCookie.setPath("/or3/itb-mshop/v2/auth");
        refreshCookie.setMaxAge(0);
        response.addCookie(refreshCookie);
        
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    
    @PostMapping(value = "/v2/auth/refresh", produces = "application/json")
    public ResponseEntity<?> refresh(@CookieValue(value = "refresh_token", required = false) String refreshToken, HttpServletResponse response) {
        if (refreshToken == null || refreshToken.isEmpty()) {
            AuthenticationErrorResponse err = new AuthenticationErrorResponse(
                400,
                "Bad Request",
                "No refresh token",
                "/itb-mshop/v2/auth/refresh"
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
        }
        try {
            jwtUtil.validateToken(refreshToken);
            if (!jwtUtil.isRefreshToken(refreshToken)) {
                AuthenticationErrorResponse err = new AuthenticationErrorResponse(
                    401,
                    "Unauthorized",
                    "Token is not a refresh token",
                    "/itb-mshop/v2/auth/refresh"
                );
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(err);
            }
            Integer userId = jwtUtil.getUserIdFromToken(refreshToken);
            String email = jwtUtil.getEmailFromToken(refreshToken);
            String access = jwtUtil.generateAccessToken(userId, email, "", "USER");
            
            return ResponseEntity.ok(new AccessTokenResponse(access));
        } catch (RuntimeException ex) {
            AuthenticationErrorResponse err = new AuthenticationErrorResponse(
                400,
                "Bad Request",
                "Invalid Token",
                "/itb-mshop/v2/auth/refresh"
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
        }
    }
    
}
