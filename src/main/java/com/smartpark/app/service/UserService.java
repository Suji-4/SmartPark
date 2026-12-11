
package com.smartpark.app.service;

import com.smartpark.app.dto.ChangePasswordRequest;
import com.smartpark.app.dto.UpdateProfileRequest;
import com.smartpark.app.dto.UserProfileResponse;
import com.smartpark.app.entity.User;
import com.smartpark.app.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "User not found"
            ));
    }

    public UserProfileResponse getProfile(String email) {

        User user = getUser(email);

        return new UserProfileResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getPhoneNumber(),
            user.getRole().getRoleName(),
            user.isActive()
        );
    }

    public UserProfileResponse updateProfile(
            String email, UpdateProfileRequest request) {

        User user = getUser(email);

        user.setName(request.getName());
        user.setPhoneNumber(request.getPhoneNumber());

        userRepository.save(user);

        return getProfile(email);
    }

    public String changePassword(
            String email, ChangePasswordRequest request) {

        User user = getUser(email);

        if (!passwordEncoder.matches(
                request.getOldPassword(), user.getPassword())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Old password is incorrect"
            );
        }

        user.setPassword(
            passwordEncoder.encode(request.getNewPassword())
        );

        userRepository.save(user);

        return "Password changed successfully";
    }
}
