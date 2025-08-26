package sit.int221.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import sit.int221.backend.dtos.UserRegistrationRequest;
import sit.int221.backend.dtos.UserRegistrationResponse;
import sit.int221.backend.entities.AccountType;
import sit.int221.backend.entities.User;
import sit.int221.backend.exceptions.DuplicateEmailException;
import sit.int221.backend.exceptions.DuplicateNicknameException;
import sit.int221.backend.exceptions.InvalidSellerRegistrationException;
import sit.int221.backend.repositories.UserRepository;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private GoogleCloudStorageService googleCloudStorageService;
    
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
        
        // Convert to response DTO
        return convertToResponse(savedUser);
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
}


