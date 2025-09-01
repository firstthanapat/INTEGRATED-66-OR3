package sit.int221.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sit.int221.backend.config.Argon2PasswordEncoder;
import sit.int221.backend.entities.User;
import sit.int221.backend.repositories.UserRepository;

@Service
public class Argon2PasswordService {
    
    @Autowired
    private Argon2PasswordEncoder argon2PasswordEncoder;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Encode a plain password to Argon2 format
     */
    public String encodePassword(String plainPassword) {
        return argon2PasswordEncoder.encode(plainPassword);
    }
    
    /**
     * Verify if a plain password matches an Argon2 hash
     */
    public boolean verifyPassword(String plainPassword, String argon2Hash) {
        return argon2PasswordEncoder.matches(plainPassword, argon2Hash);
    }
    
    /**
     * Update user password to Argon2 format
     */
    public void updateUserPassword(Integer userId, String newPlainPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String argon2Password = argon2PasswordEncoder.encode(newPlainPassword);
        user.setPassword(argon2Password);
        userRepository.save(user);
        
        System.out.println("User " + user.getEmail() + " password updated to Argon2");
    }
    
    /**
     * Create a new user with Argon2 password
     */
    public User createUserWithArgon2Password(String email, String plainPassword, String nickname, String fullName) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(argon2PasswordEncoder.encode(plainPassword));
        user.setNickName(nickname);
        user.setFullName(fullName);
        user.setIsActive(true);
        
        return userRepository.save(user);
    }
}
