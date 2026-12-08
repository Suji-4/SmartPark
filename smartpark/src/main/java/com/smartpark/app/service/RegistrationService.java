
package com.smartpark.app.service;

import com.smartpark.app.dto.RegistrationRequest;
import com.smartpark.app.entity.Role;
import com.smartpark.app.entity.User;
import com.smartpark.app.repository.RoleRepository;
import com.smartpark.app.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(RegistrationRequest request) {

        // Check whether email already exists
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException(
                "Email is already registered"
            );
        }

        // Find default user role
        Role role = roleRepository.findByRoleName("ROLE_USER")
                .orElseThrow(() ->
                    new IllegalStateException(
                        "ROLE_USER not found in database"
                    )
                );

        // Create new user
        User user = new User();

        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(
            passwordEncoder.encode(request.password())
        );
        user.setPhoneNumber(request.phoneNumber());
        user.setRole(role);
        user.setActive(true);

        // Save user in MySQL
        userRepository.save(user);
    }
}
