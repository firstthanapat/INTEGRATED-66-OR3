package sit.int221.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import sit.int221.backend.dtos.UserRegistrationRequest;
import sit.int221.backend.dtos.UserRegistrationResponse;
import sit.int221.backend.dtos.UserResponseDto;
import sit.int221.backend.dtos.profiles.UserProfileResponse;
import sit.int221.backend.dtos.profiles.UserProfileUpdateRequest;
import sit.int221.backend.dtos.LoginResponse;
import sit.int221.backend.entities.AccountType;
import sit.int221.backend.entities.User;
import sit.int221.backend.exceptions.AccountNotActivatedException;
import sit.int221.backend.exceptions.DuplicateUserDataException;
import sit.int221.backend.exceptions.InvalidSellerRegistrationException;
import sit.int221.backend.exceptions.InvalidVerificationTokenException;
import sit.int221.backend.exceptions.UserNotFoundException;

import sit.int221.backend.repositories.UserRepository;
import sit.int221.backend.utils.JwtUtil;
import io.jsonwebtoken.Claims;

import java.util.List;
import java.util.ArrayList;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private GoogleCloudStorageService googleCloudStorageService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private EmailService emailService;
    
    public UserRegistrationResponse registerUser(UserRegistrationRequest request) {
        // Validate seller registration if user type is SELLER
        if ("SELLER".equals(request.getUserType()) && !request.isValidSellerRegistration()) {
            throw new InvalidSellerRegistrationException("All seller fields are required for seller registration");
        }
        
        // Check for duplicate email and nickname
        List<String> duplicateFields = new ArrayList<>();
        
        if (userRepository.existsByEmail(request.getEmail())) {
            duplicateFields.add("email");
        }
        
        if (userRepository.existsByNickname(request.getNickName())) {
            duplicateFields.add("nickname");
        }
        
        // If there are duplicate fields, throw exception with all duplicates
        if (!duplicateFields.isEmpty()) {
            StringBuilder message = new StringBuilder("Duplicate data found: ");
            for (int i = 0; i < duplicateFields.size(); i++) {
                if (i > 0) message.append(", ");
                if (duplicateFields.get(i).equals("email")) {
                    message.append("Email already exists: ").append(request.getEmail());
                } else if (duplicateFields.get(i).equals("nickname")) {
                    message.append("Nickname already exists: ").append(request.getNickName());
                }
            }
            throw new DuplicateUserDataException(message.toString(), duplicateFields);
        }
        
        // Create new user
        User user = new User();
        user.setNickName(request.getNickName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setUserType(AccountType.valueOf(request.getUserType()));
        
        // Save user to database first to get the user ID
        User savedUser = userRepository.save(user);
        
        // Set seller specific fields if user type is SELLER
        if ("SELLER".equals(request.getUserType())) {
            user.setPhoneNumber(request.getPhoneNumber());
            user.setBankAccount(request.getBankAccount());
            user.setBankName(request.getBankName());
            user.setIdCardNumber(request.getIdCardNumber());
            
            // Upload ID card images to Google Cloud Storage using user ID
            try {
                if (request.getIdCardImageFront() != null && !request.getIdCardImageFront().isEmpty()) {
                    String frontImageUrl = googleCloudStorageService.uploadFile(
                        request.getIdCardImageFront(), 
                        "user-id-cards/" + savedUser.getId() + "/front_" + savedUser.getId() + ".jpg"
                    );
                    user.setIdCardImageFront(frontImageUrl);
                }
                
                if (request.getIdCardImageBack() != null && !request.getIdCardImageBack().isEmpty()) {
                    String backImageUrl = googleCloudStorageService.uploadFile(
                        request.getIdCardImageBack(), 
                        "user-id-cards/" + savedUser.getId() + "/back_" + savedUser.getId() + ".jpg"
                    );
                    user.setIdCardImageBack(backImageUrl);
                }
                
                // Update user with image URLs
                userRepository.save(user);
            } catch (Exception e) {
                throw new RuntimeException("Failed to upload ID card images: " + e.getMessage());
            }
        }
        
        // Generate verification token and send email (no database storage)
        String verificationToken = jwtUtil.generateEmailVerificationToken(savedUser.getId(), savedUser.getEmail());
        
        // Send verification email
        emailService.sendVerificationEmail(savedUser.getEmail(), verificationToken, savedUser.getFullName());
        
        // Convert to response DTO
        return convertToResponse(user);
    }

    public UserProfileResponse getUserProfile(Integer id, String accessToken) {
        // Validate token and ensure id in token matches requested id
        Claims claims = jwtUtil.validateToken(accessToken);
        if (!jwtUtil.isAccessToken(accessToken)) {
            throw new RuntimeException("Invalid token type: access token required");
        }
        Integer tokenUserId = claims.get("id", Integer.class);
        if (tokenUserId == null || !tokenUserId.equals(id)) {
            throw new RuntimeException("Forbidden: request user id not matched with id in access token");
        }
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found"));
        if (user.getIsActive() == null || !user.getIsActive()) {
            throw new AccountNotActivatedException("User is not active");
        }
        UserProfileResponse dto = new UserProfileResponse();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setUserType(user.getUserType().name());
        dto.setNickName(user.getNickName());
        if (user.getUserType() == AccountType.SELLER) {
            dto.setPhoneNumber(user.getPhoneNumber());
            dto.setBankName(user.getBankName());
            dto.setBankAccount(user.getBankAccount());
        }
        return dto;
    }

    public UserProfileResponse updateUserProfile(Integer id, String accessToken, UserProfileUpdateRequest body) {
        // Validate token id match
        Claims claims = jwtUtil.validateToken(accessToken);
        if (!jwtUtil.isAccessToken(accessToken)) {
            throw new RuntimeException("Invalid token type: access token required");
        }
        Integer tokenUserId = claims.get("id", Integer.class);
        if (tokenUserId == null || !tokenUserId.equals(id)) {
            throw new RuntimeException("Forbidden: request user id not matched with id in access token");
        }
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found"));
        if (user.getIsActive() == null || !user.getIsActive()) {
            throw new AccountNotActivatedException("User is not active");
        }
        boolean changed = false;
        if (body.getNickName() != null && !body.getNickName().equals(user.getNickName())) {
            user.setNickName(body.getNickName());
            changed = true;
        }
        if (body.getFullName() != null && !body.getFullName().equals(user.getFullName())) {
            user.setFullName(body.getFullName());
            changed = true;
        }
        // Email is read-only by requirement; ignore if provided
        if (changed) {
            userRepository.save(user);
        }
        UserProfileResponse dto = new UserProfileResponse();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setUserType(user.getUserType().name());
        dto.setNickName(user.getNickName());
        if (user.getUserType() == AccountType.SELLER) {
            dto.setPhoneNumber(user.getPhoneNumber());
            dto.setBankName(user.getBankName());
            dto.setBankAccount(user.getBankAccount());
        }
        return dto;
    }
    
    public UserResponseDto verifyEmail(String jwtToken) {
        try {
            System.out.println("Verifying email with token: " + jwtToken);
            
            // Validate JWT token first
            Claims claims = jwtUtil.validateToken(jwtToken);
            String type = claims.get("type", String.class);
            if (type != null && !"email_verification".equals(type)) {
                throw new InvalidVerificationTokenException("Invalid verification token type");
            }
            String email = claims.get("email", String.class);
            Integer userId = claims.get("userId", Integer.class);  
            
            System.out.println("JWT token validated. Email: " + email + ", UserId: " + userId);
            
            // Find user by ID from JWT token
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UserNotFoundException("User does not exist"));
            
            // Verify that the email matches the JWT claims
            if (!user.getEmail().equals(email)) {
                System.out.println("Email mismatch");
                throw new InvalidVerificationTokenException("Invalid verification token");
            }
            
            // Check if JWT token is expired
            if (jwtUtil.isTokenExpired(jwtToken)) {
                System.out.println("JWT token is expired");
                throw new InvalidVerificationTokenException("Verification token has expired");
            }
            
            // Check if already verified - if already active, throw specific exception
            if (user.getIsActive()) {
                System.out.println("Email already verified for user: " + user.getId());
                throw new InvalidVerificationTokenException("Account already active");
            }
            
            // Activate user
            user.setIsActive(true);
            User updatedUser = userRepository.save(user);
            System.out.println("User activated successfully: " + updatedUser.getId());
            
            return convertToUserResponseDto(updatedUser);
            
        } catch (InvalidVerificationTokenException e) {
            throw e;
        } catch (Exception e) {
            System.out.println("Verification error: " + e.getMessage());
            throw new InvalidVerificationTokenException("Invalid verification token");
        }
    }
    
    public LoginResponse loginUser(String email, String password) {
        try {
            // Find user by email
            User user = userRepository.findByEmail(email)
                    .orElse(null);
            
            // If user not found, return null
            if (user == null) {
                return null;
            }
            
            // Try to verify password with current encoder (Argon2)
            boolean matches = passwordEncoder.matches(password, user.getPassword());
            
            // If password matches and it's not already in Argon2 format, update it
            if (matches && !isArgon2Password(user.getPassword())) {
                // Update password to Argon2 format
                user.setPassword(passwordEncoder.encode(password));
                userRepository.save(user);
                System.out.println("User " + user.getEmail() + " password migrated to Argon2");
            }
            
            if (matches) {
                // Check if user is active (email verified)
                if (!user.getIsActive()) {
                    // Password is correct but account is not activated - return special response
                    throw new AccountNotActivatedException("Account not activated");
                }
                
                // Generate tokens with all required claims
                String accessToken = jwtUtil.generateAccessToken(
                    user.getId(), 
                    user.getEmail(), 
                    user.getNickName(), 
                    user.getUserType().toString()
                );
                String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getEmail());
                return new LoginResponse(accessToken, refreshToken, user.getNickName(), user.getId(), user.getUserType().toString());
            }
            
            return null;
            
        } catch (AccountNotActivatedException e) {
            throw e;
        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Check if a password hash is in argon2 format
     */
    private boolean isArgon2Password(String password) {
        return password != null && password.startsWith("$argon2id$");
    }

    
    private UserRegistrationResponse convertToResponse(User user) {
        UserRegistrationResponse response = new UserRegistrationResponse();
        response.setId(user.getId());
        response.setNickName(user.getNickName());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setIsActive(user.getIsActive());
        response.setUserType(user.getUserType().name());
        return response;
    }
    
    private UserResponseDto convertToUserResponseDto(User user) {
        UserResponseDto response = new UserResponseDto();
        response.setId(user.getId());
        response.setNickName(user.getNickName());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setIsActive(user.getIsActive());
        response.setUserType(user.getUserType().name());
        return response;
    }
}


