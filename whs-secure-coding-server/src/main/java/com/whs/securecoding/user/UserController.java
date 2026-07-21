package com.whs.securecoding.user;

import com.whs.securecoding.user.dto.ChangePasswordRequest;
import com.whs.securecoding.user.dto.UpdateProfileRequest;
import com.whs.securecoding.user.dto.UserMeResponse;
import com.whs.securecoding.user.dto.UserSummaryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/{id}")
    public UserSummaryResponse getProfile(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new UserSummaryResponse(user.getId(), user.getNickname(), user.getBio());
    }

    @GetMapping("/me")
    public UserMeResponse getMe(@AuthenticationPrincipal Long userId) {
        return toMeResponse(getCurrentUser(userId));
    }

    @PatchMapping("/me")
    @Transactional
    public UserMeResponse updateProfile(@AuthenticationPrincipal Long userId,
                                         @Valid @RequestBody UpdateProfileRequest request) {
        User user = getCurrentUser(userId);
        user.setBio(request.bio());
        return toMeResponse(user);
    }

    @PatchMapping("/me/password")
    @Transactional
    public void changePassword(@AuthenticationPrincipal Long userId,
                                @Valid @RequestBody ChangePasswordRequest request) {
        User user = getCurrentUser(userId);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "현재 비밀번호가 올바르지 않습니다");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    }

    private User getCurrentUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private UserMeResponse toMeResponse(User user) {
        return new UserMeResponse(user.getId(), user.getUsername(), user.getNickname(), user.getBio(),
                user.getPoints(), user.getRole(), user.getStatus());
    }
}
