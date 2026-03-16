package com.deloitte.issuetracking.userservice.service.impl;

import com.deloitte.issuetracking.userservice.client.IssueServiceRestClient;
import com.deloitte.issuetracking.userservice.dto.*;
import com.deloitte.issuetracking.userservice.exception.*;
import com.deloitte.issuetracking.userservice.enums.*;
import com.deloitte.issuetracking.userservice.model.*;
import com.deloitte.issuetracking.userservice.repository.*;
import com.deloitte.issuetracking.userservice.service.UserService;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final IssueServiceRestClient issueServiceRestClient;

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Optional<UserDTO> signUp(SignUpDTO dto) {
        log.info("Sign-up request for email: {}", dto.email());

        // Business validation
        if (dto.name() == null || dto.name().isBlank()) {
            throw new InvalidInputException("name", "must not be blank");
        }
        if (dto.email() == null || !dto.email().contains("@")) {
            throw new InvalidInputException("email", "must be a valid email address");
        }
        if (dto.password() == null || dto.password().length() < 6) {
            throw new InvalidInputException("password", "must be at least 6 characters");
        }
        if (dto.role() == null) {
            throw new InvalidInputException("role", "must be 'project owner' or 'assignee'");
        }

        // Uniqueness check
        Optional<User> existing = userRepository.findByEmail(dto.email());
        if (existing.isPresent()) {
            log.warn("Sign-up rejected duplicate email: {}", dto.email());
            throw new DuplicateResourceException("User", "email", dto.email());
        }

        User user = User.builder()
                .name(dto.name())
                .email(dto.email())
                .password(passwordEncoder.encode(dto.password()))
                .profileImage(dto.profileImage())
                .role(dto.role()) 
                .build();

        User saved = userRepository.save(user);
        log.info("User created successfully with id: {}", saved.getUserId());

        return Optional.of(mapToDTO(saved));
    }

    @Override
    public Optional<UserDTO> login(LoginDTO dto) {
        log.info("Login attempt for email: {}", dto.email());

        if (dto.email() == null || dto.email().isBlank()) {
            throw new InvalidInputException("email", "must not be blank");
        }
        if (dto.password() == null || dto.password().isBlank()) {
            throw new InvalidInputException("password", "must not be blank");
        }

        User user = userRepository.findByEmail(dto.email())
                .orElseThrow(() -> {
                    log.warn("Login failed as no account for email: {}", dto.email());
                    return new InvalidCredentialsException();
                });

        if (!passwordEncoder.matches(dto.password(), user.getPassword())) {
            log.warn("Login failed wrong password for email: {}", dto.email());
            throw new InvalidCredentialsException();
        }

        log.info("Login successful for userId: {}", user.getUserId());
        return Optional.of(mapToDTO(user));
    }

    @Override
    public List<UserDTO> getAllUsers() {
        log.info("Fetching all users");
        return userRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<UserDTO> getUserById(Integer userId) {
        log.info("Fetching user by id: {}", userId);
        return userRepository.findById(userId).map(this::mapToDTO);
    }

    @Override
    public Optional<UserDTO> getUserByName(String name) {
        log.info("Fetching user by name: {}", name);
        return userRepository.findByName(name).map(this::mapToDTO);
    }

    private UserDTO mapToDTO(User user) {
        return new UserDTO(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getProfileImage(),
                user.getRole()); 
    }

    @Override
    public List<IssueViewDTO> getIssuesByUserId(Integer userId) {
        log.info("Fetching issues for userId: {} via issue-service (RestTemplate)", userId);
        // Validate user exists locally before making the inter-service call
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return issueServiceRestClient.getIssuesByAssigneeId(userId);
    }

    @Override
    public List<IssueViewDTO> getIssuesByEmail(String email) {
        log.info("Fetching issues for email: '{}' via issue-service (RestTemplate)", email);
        // Resolve email → userId locally, then delegate to issue-service
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return issueServiceRestClient.getIssuesByAssigneeId(user.getUserId());
    }
}
