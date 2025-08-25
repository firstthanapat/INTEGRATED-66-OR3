package sit.int221.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import sit.int221.backend.dtos.UserRegistrationRequest;
import sit.int221.backend.dtos.UserRegistrationResponse;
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
        user.setUserType(request.getUserType());
        
        // Set seller specific fields if user type is SELLER
        if ("SELLER".equals(request.getUserType())) {
            user.setPhoneNumber(request.getPhoneNumber());
            user.setBankAccount(request.getBankAccount());
            user.setIdCardNumber(request.getIdCardNumber());
            user.setIdCardImageFront(request.getIdCardImageFront());
            user.setIdCardImageBack(request.getIdCardImageBack());
        }
        
        // Save user to database
        User savedUser = userRepository.save(user);
        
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
        response.setUserType(user.getUserType());
        return response;
    }
}


