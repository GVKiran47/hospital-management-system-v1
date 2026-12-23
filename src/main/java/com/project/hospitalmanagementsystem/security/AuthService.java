package com.project.hospitalmanagementsystem.security;

import com.project.hospitalmanagementsystem.dto.LoginRequestDto;
import com.project.hospitalmanagementsystem.dto.LoginResponseDto;
import com.project.hospitalmanagementsystem.dto.SignUpRequestDto;
import com.project.hospitalmanagementsystem.dto.SignupResponseDto;
import com.project.hospitalmanagementsystem.entity.User;
import com.project.hospitalmanagementsystem.entity.type.RoleType;
import com.project.hospitalmanagementsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AuthUtil authUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.getUsername(),
                        loginRequestDto.getPassword()
                )
        );

        User user = (User) authentication.getPrincipal();
        String token = authUtil.generateAccessToken(user);

        return new LoginResponseDto(token, user.getId());
    }

    public SignupResponseDto signup(SignUpRequestDto signupRequestDto) {
        if (userRepository.findByUsername(signupRequestDto.getUsername()).isPresent()) {
            throw new IllegalArgumentException("User already exists");
        }

        User user = userRepository.save(User.builder()
                .username(signupRequestDto.getUsername())
                .password(passwordEncoder.encode(signupRequestDto.getPassword()))
                .providerId("local")
                .roles(Set.of(RoleType.PATIENT))
                .build());

        return new SignupResponseDto(user.getId(), user.getUsername());
    }
}
