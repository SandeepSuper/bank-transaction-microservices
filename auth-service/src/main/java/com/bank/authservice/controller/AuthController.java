package com.bank.authservice.controller;

import com.bank.authservice.dto.AuthResponseDTO;
import com.bank.authservice.dto.UserAuthRequestDTO;
import com.bank.authservice.dto.UserLoginDto;
import com.bank.authservice.entity.User;
import com.bank.authservice.enums.UserRole;
import com.bank.authservice.enums.UserStatus;
import com.bank.authservice.repository.UserRepository;
import com.bank.authservice.response.ApiResponse;
import com.bank.authservice.service.impl.UserServiceImpl;
import com.bank.authservice.utility.JwtUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserServiceImpl userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Void>> signup(@Valid @RequestBody UserAuthRequestDTO dto) {
        if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
            ApiResponse<Void> response = new ApiResponse<>(false,
                    HttpStatus.BAD_REQUEST.value(),
                    "Username already exists",
                    null);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(UserRole.USER)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        userRepository.save(user);

        ApiResponse<Void> response = new ApiResponse<>(
                true,
                HttpStatus.CREATED.value(),
                "User registration successful",
                null
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> login(@Valid @RequestBody UserLoginDto dto){

        Authentication authenticate = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
        );

        UserDetails userDetails = (UserDetails) authenticate.getPrincipal();

        String token = jwtUtils.generateToken(userDetails.getUsername());
        Date expirationTime = jwtUtils.extractExpiration(token);

        AuthResponseDTO responseDTO = new AuthResponseDTO(token, expirationTime);

        ApiResponse<AuthResponseDTO> response = new ApiResponse<>(
                true,
                HttpStatus.OK.value(),
                "Login successful",
                responseDTO
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{id}")
    public User findUserById(@PathVariable Long id) throws Exception {
        return userService.findUserById(id);
    }
}
