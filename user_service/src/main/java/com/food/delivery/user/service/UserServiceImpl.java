package com.food.delivery.user.service;

import com.food.delivery.user.dto.AuthResponseDto;
import com.food.delivery.user.dto.UserDto;
import com.food.delivery.user.dto.UserLoginDto;
import com.food.delivery.user.dto.UserProfileDto;
import com.food.delivery.user.event.EventPublisher;
import com.food.delivery.user.model.Address;
import com.food.delivery.user.model.Role;
import com.food.delivery.user.model.User;
import com.food.delivery.user.repository.AddressRepository;
import com.food.delivery.user.repository.RoleRepository;
import com.food.delivery.user.repository.UserRepository;
import com.food.delivery.user.security.JwtTokenProvider;
import com.food.delivery.user.user.UserMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final EventPublisher eventPublisher;
    private final EmailService emailService;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           AddressRepository addressRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtTokenProvider jwtTokenProvider,
                           EventPublisher eventPublisher,
                           EmailService emailService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.addressRepository = addressRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.eventPublisher = eventPublisher;
        this.emailService = emailService;
    }

    @Override
    public User create(User user) {
        return userRepository.save(user);
    }

    @Override
    public Optional<User> getById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public List<UserDto> getAll() {
        return userRepository.findAll().stream()
                .map(UserMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public User update(Long id, User userUpdates) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (userUpdates.getPassword() != null && !userUpdates.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(userUpdates.getPassword()));
        }
        existing.setFirstName(userUpdates.getFirstName());
        existing.setLastName(userUpdates.getLastName());
        // addresses — корректная обработка
        if (userUpdates.getAddresses() != null) {
            existing.getAddresses().clear();
            for (Address a : userUpdates.getAddresses()) {
                a.setUser(existing);
                existing.getAddresses().add(a);
            }
        }
        return userRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public AuthResponseDto login(UserLoginDto loginDto) {
        if (loginDto == null) throw new IllegalArgumentException("Login data is required");

        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword())
        );
        String token = jwtTokenProvider.generateToken(authentication);
        long expiresInSeconds = jwtTokenProvider.getValidityInMs() / 1000;
        return AuthResponseDto.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(expiresInSeconds)
                .build();
    }

    @Override
    public User register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email is already taken");
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username is already taken");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_USER")));
        user.getRoles().add(userRole);

        User saved = userRepository.save(user);

        if (emailService != null) {
            try {
                emailService.sendEmail(saved.getEmail(), "Welcome", "Thanks for registering!");
            } catch (Exception ignored) { }
        }

        if (eventPublisher != null) {
            eventPublisher.publishUserRegistered(saved);
        }

        return saved;
    }

    public void updatePassword(Long userId, UserProfileDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (dto.getOldPassword() != null) {
            if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
                throw new IllegalArgumentException("Old password is incorrect");
            }

            if (dto.getNewPassword() != null && dto.getNewPassword().equals(dto.getNewPasswordConfirm())) {
                user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
                userRepository.save(user);
            } else {
                throw new IllegalArgumentException("New password and confirmation do not match");
            }
        }
    }
}
