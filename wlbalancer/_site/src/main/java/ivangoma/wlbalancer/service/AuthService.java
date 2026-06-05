package ivangoma.wlbalancer.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ivangoma.wlbalancer.config.JwtService;
import ivangoma.wlbalancer.dto.AuthResponse;
import ivangoma.wlbalancer.dto.LoginRequest;
import ivangoma.wlbalancer.dto.RegisterRequest;
import ivangoma.wlbalancer.model.Role;
import ivangoma.wlbalancer.model.User;
import ivangoma.wlbalancer.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor

public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @SuppressWarnings("null")
    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.username()))
            throw new IllegalArgumentException("El username ja existeix");

        User user = User.builder()
        .username(request.username())
        .password(passwordEncoder.encode(request.password()))
        .role(Role.USER)
        .build();
        userRepository.save(user);
        
        return new AuthResponse(jwtService.generateToken(user));
    }

    public AuthResponse login(LoginRequest request) {
    
    authenticationManager.authenticate( new UsernamePasswordAuthenticationToken(request.username(), request.password()));
    User user = userRepository.findByUsername(request.username()).orElseThrow();
    return new AuthResponse(jwtService.generateToken(user));
    }
}
