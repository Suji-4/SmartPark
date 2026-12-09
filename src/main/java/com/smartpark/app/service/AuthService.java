
package com.smartpark.app.service;

import com.smartpark.app.dto.LoginRequest;
import com.smartpark.app.dto.LoginResponse;
import com.smartpark.app.dto.RegisterRequest;
import com.smartpark.app.entity.Role;
import com.smartpark.app.entity.User;
import com.smartpark.app.repository.RoleRepository;
import com.smartpark.app.repository.UserRepository;
import com.smartpark.app.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // USER REGISTRATION
    public Object register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email already registered"
            );
        }

        Role role = roleRepository.findByRoleName("USER")
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "USER role not found"
            ));

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(
            passwordEncoder.encode(request.getPassword())
        );
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(role);
        user.setActive(true);

        userRepository.save(user);

        return "User registered successfully";
    }

    // USER LOGIN
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            ));

        boolean passwordMatches = passwordEncoder.matches(
            request.getPassword(),
            user.getPassword()
        );

        // TEMPORARY DEBUG OUTPUT
        System.out.println("Email found: " + user.getEmail());
        System.out.println("Active: " + user.isActive());
        System.out.println("Password matches: " + passwordMatches);

        if (!user.isActive() || !passwordMatches) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            );
        }

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().getRoleName()
        );

        return new LoginResponse(
            token,
            user.getEmail(),
            user.getRole().getRoleName()
        );
    }
}
