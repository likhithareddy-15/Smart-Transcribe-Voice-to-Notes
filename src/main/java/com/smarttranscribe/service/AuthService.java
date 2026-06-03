package com.smarttranscribe.service;

import com.smarttranscribe.dto.*;
import com.smarttranscribe.entity.User;
import com.smarttranscribe.entity.UserPreference;
import com.smarttranscribe.exception.BadRequestException;
import com.smarttranscribe.exception.ResourceNotFoundException;
import com.smarttranscribe.repository.*;
import com.smarttranscribe.security.CustomUserDetailsService;
import com.smarttranscribe.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final AudioFileRepository audioFileRepository;
    private final TranscriptionRepository transcriptionRepository;
    private final NoteRepository noteRepository;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username '" + request.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email '" + request.getEmail() + "' is already registered");
        }

        User user = User.builder()
                .username(request.getUsername().toLowerCase())
                .email(request.getEmail().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .role(User.Role.USER)
                .isActive(true)
                .emailVerified(true)
                .build();

        user = userRepository.save(user);

        // Create default preferences
        UserPreference prefs = UserPreference.builder()
                .user(user)
                .theme("dark")
                .defaultLanguage("en")
                .autoSummarize(true)
                .emailNotifications(true)
                .notesFormat("structured")
                .build();
        userPreferenceRepository.save(prefs);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtTokenProvider.generateToken(userDetails);

        log.info("New user registered: {}", user.getUsername());

        return AuthResponse.builder()
                .success(true)
                .message("Registration successful! Welcome to Smart Transcribe.")
                .token(token)
                .type("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .build();
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsernameOrEmail(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userDetailsService.loadUserEntityByUsername(userDetails.getUsername());

        userRepository.updateLastLogin(user.getId(), LocalDateTime.now());

        String token = jwtTokenProvider.generateToken(userDetails);

        log.info("User logged in: {}", user.getUsername());

        return AuthResponse.builder()
                .success(true)
                .message("Login successful! Welcome back, " + user.getFullName() + "!")
                .token(token)
                .type("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .profilePicture(user.getProfilePicture())
                .build();
    }

    @Transactional(readOnly = true)
    public UserDto getUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", null));

        Long totalAudioFiles = audioFileRepository.countByUserId(user.getId());
        Long totalNotes = noteRepository.countByUserId(user.getId());
        Long totalWordCount = transcriptionRepository.sumWordCountByUserId(user.getId());

        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .profilePicture(user.getProfilePicture())
                .role(user.getRole().name())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .lastLogin(user.getLastLogin())
                .totalAudioFiles(totalAudioFiles)
                .totalNotes(totalNotes)
                .totalWordCount(totalWordCount != null ? totalWordCount : 0L)
                .build();
    }

    @Transactional
    public UserDto updateProfile(String username, UserDto updateDto) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (updateDto.getFullName() != null) user.setFullName(updateDto.getFullName());
        if (updateDto.getProfilePicture() != null) user.setProfilePicture(updateDto.getProfilePicture());

        userRepository.save(user);
        return getUserProfile(username);
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("Password changed for user: {}", username);
    }
}
