package sit.int221.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import sit.int221.backend.dtos.UserRegistrationRequest;
import sit.int221.backend.dtos.UserRegistrationResponse;
import sit.int221.backend.dtos.UserResponseDto;
import sit.int221.backend.entities.AccountType;
import sit.int221.backend.entities.User;
import sit.int221.backend.exceptions.DuplicateEmailException;
import sit.int221.backend.exceptions.DuplicateNicknameException;
import sit.int221.backend.exceptions.InvalidSellerRegistrationException;
import sit.int221.backend.exceptions.InvalidVerificationTokenException;
import sit.int221.backend.exceptions.EmailAlreadyVerifiedException;
import sit.int221.backend.repositories.UserRepository;
import sit.int221.backend.utils.JwtUtil;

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
        
        // Check for duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already exists: " + request.getEmail());
        }
        
        // Check for duplicate nickname
        if (userRepository.existsByNickname(request.getNickName())) {
            throw new DuplicateNicknameException("Nickname already exists: " + request.getNickName());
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
        
        // Generate verification token and send email
        String verificationToken = jwtUtil.generateEmailVerificationToken(savedUser.getId(), savedUser.getEmail());
        emailService.sendVerificationEmail(savedUser.getEmail(), verificationToken, savedUser.getFullName());
        
        // Convert to response DTO
        return convertToResponse(savedUser);
    }
    
    public UserResponseDto verifyEmail(String jwtToken) {
        try {
            System.out.println("Verifying email with token: " + jwtToken);
            
            // Validate token
            if (jwtUtil.isTokenExpired(jwtToken)) {
                System.out.println("Token is expired");
                throw new InvalidVerificationTokenException("Verification token has expired");
            }
            
            Integer userId = jwtUtil.getUserIdFromToken(jwtToken);
            String email = jwtUtil.getEmailFromToken(jwtToken);
            
            System.out.println("Extracted userId: " + userId + ", email: " + email);
            
            // Find user
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new InvalidVerificationTokenException("User not found"));
            
            // Check if email matches
            if (!user.getEmail().equals(email)) {
                System.out.println("Email mismatch: expected " + user.getEmail() + ", got " + email);
                throw new InvalidVerificationTokenException("Email mismatch in verification token");
            }
            
            // Check if already verified
            if (user.getIsActive()) {
                System.out.println("Email already verified for user: " + user.getId());
                throw new EmailAlreadyVerifiedException("Email already verified");
            }
            
            // Activate user
            user.setIsActive(true);
            User updatedUser = userRepository.save(user);
            System.out.println("User activated successfully: " + updatedUser.getId());
            
            return convertToUserResponseDto(updatedUser);
            
        } catch (InvalidVerificationTokenException | EmailAlreadyVerifiedException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidVerificationTokenException("Invalid verification token");
        }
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


