package sit.int221.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import sit.int221.backend.dtos.UserRegistrationRequest;
import sit.int221.backend.dtos.UserRegistrationResponse;
import sit.int221.backend.dtos.UserResponseDto;
import sit.int221.backend.dtos.LoginResponse;
import sit.int221.backend.entities.AccountType;
import sit.int221.backend.entities.User;
import sit.int221.backend.exceptions.DuplicateEmailException;
import sit.int221.backend.exceptions.DuplicateNicknameException;
import sit.int221.backend.exceptions.DuplicateUserDataException;
import sit.int221.backend.exceptions.InvalidSellerRegistrationException;
import sit.int221.backend.exceptions.InvalidVerificationTokenException;
import sit.int221.backend.exceptions.EmailAlreadyVerifiedException;
import sit.int221.backend.repositories.UserRepository;
import sit.int221.backend.utils.JwtUtil;
import io.jsonwebtoken.Claims;

import java.time.Instant;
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
        
        // Generate verification token and save to database
        String verificationToken = jwtUtil.generateEmailVerificationToken(savedUser.getId(), savedUser.getEmail());
        Instant tokenExpiry = Instant.now().plusSeconds(86400); // 24 hours
        
        user.setVerificationToken(verificationToken);
        user.setTokenExpiry(tokenExpiry);
        userRepository.save(user);
        
        // Send verification email
        emailService.sendVerificationEmail(savedUser.getEmail(), verificationToken, savedUser.getFullName());
        
        // Convert to response DTO
        return convertToResponse(user);
    }
    
    public UserResponseDto verifyEmail(String jwtToken) {
        try {
            System.out.println("Verifying email with token: " + jwtToken);
            
            // Validate JWT token first
            Claims claims = jwtUtil.validateToken(jwtToken);
            String email = claims.get("email", String.class);
            Integer userId = claims.get("userId", Integer.class);
            
            System.out.println("JWT token validated. Email: " + email + ", UserId: " + userId);
            
            // Find user by verification token
            User user = userRepository.findByVerificationToken(jwtToken)
                    .orElseThrow(() -> new InvalidVerificationTokenException("Invalid verification token"));
            
            // Verify that the user ID and email match the JWT claims
            if (!user.getId().equals(userId) || !user.getEmail().equals(email)) {
                System.out.println("User ID or email mismatch");
                throw new InvalidVerificationTokenException("Invalid verification token");
            }
            
            // Check if token is expired (both JWT and database expiry)
            if (jwtUtil.isTokenExpired(jwtToken)) {
                System.out.println("JWT token is expired");
                throw new InvalidVerificationTokenException("Verification token has expired");
            }
            
            if (user.getTokenExpiry() != null && user.getTokenExpiry().isBefore(Instant.now())) {
                System.out.println("Database token is expired");
                throw new InvalidVerificationTokenException("Verification token has expired");
            }
            
            // Check if already verified
            if (user.getIsActive()) {
                System.out.println("Email already verified for user: " + user.getId());
                throw new EmailAlreadyVerifiedException("Email already verified");
            }
            
            // Activate user and clear verification token
            user.setIsActive(true);
            user.setVerificationToken(null);
            user.setTokenExpiry(null);
            User updatedUser = userRepository.save(user);
            System.out.println("User activated successfully: " + updatedUser.getId());
            
            return convertToUserResponseDto(updatedUser);
            
        } catch (InvalidVerificationTokenException | EmailAlreadyVerifiedException e) {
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
            
            // Check if user is active (email verified)
            if (!user.getIsActive()) {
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
                // Generate tokens
                String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail());
                String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getEmail());
                return new LoginResponse(accessToken, refreshToken);
            }
            
            return null;
            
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


