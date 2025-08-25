package sit.int221.backend.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.ModelAttribute;
import sit.int221.backend.dtos.UserRegistrationRequest;
import sit.int221.backend.dtos.UserRegistrationResponse;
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
}

