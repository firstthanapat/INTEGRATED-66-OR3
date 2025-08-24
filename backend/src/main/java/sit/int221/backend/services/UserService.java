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
        // Validate seller registration if account type is SELLER
        if (request.getAccountType() == User.AccountType.SELLER && !request.isValidSellerRegistration()) {
            throw new InvalidSellerRegistrationException("All seller fields are required for seller registration");
        }
        
        // Check for duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already exists: " + request.getEmail());
        }
        
        // Check for duplicate nickname
        if (userRepository.existsByNickname(request.getNickname())) {
            throw new DuplicateNicknameException("Nickname already exists: " + request.getNickname());
        }
        
        // Create new user
        User user = new User();
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullname(request.getFullname());
        user.setAccountType(request.getAccountType());
        
        // Set seller specific fields if account type is SELLER
        if (request.getAccountType() == User.AccountType.SELLER) {
            user.setMobileNumber(request.getMobileNumber());
            user.setBankAccountNumber(request.getBankAccountNumber());
            user.setBankName(request.getBankName());
            user.setNationalIdNumber(request.getNationalIdNumber());
            user.setNationalIdFrontPhoto(request.getNationalIdFrontPhoto());
            user.setNationalIdBackPhoto(request.getNationalIdBackPhoto());
        }
        
        // Save user to database
        User savedUser = userRepository.save(user);
        
        // Convert to response DTO
        return convertToResponse(savedUser);
    }
    
    private UserRegistrationResponse convertToResponse(User user) {
        UserRegistrationResponse response = new UserRegistrationResponse();
        response.setId(user.getId());
        response.setNickname(user.getNickname());
        response.setEmail(user.getEmail());
        response.setFullname(user.getFullname());
        response.setAccountType(user.getAccountType());
        response.setMobileNumber(user.getMobileNumber());
        response.setBankAccountNumber(user.getBankAccountNumber());
        response.setBankName(user.getBankName());
        response.setNationalIdNumber(user.getNationalIdNumber());
        response.setNationalIdFrontPhoto(user.getNationalIdFrontPhoto());
        response.setNationalIdBackPhoto(user.getNationalIdBackPhoto());
        response.setIsActive(user.getIsActive());
        response.setCreatedOn(user.getCreatedOn());
        response.setUpdatedOn(user.getUpdatedOn());
        return response;
    }
}


