package ivangoma.wlbalancer.service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;


import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ivangoma.wlbalancer.config.JwtService;
import ivangoma.wlbalancer.dto.AuthResponse;
import ivangoma.wlbalancer.dto.ChangePasswordDTO;
import ivangoma.wlbalancer.dto.UserRequestDTO;
import ivangoma.wlbalancer.dto.UserResponseDTO;
import ivangoma.wlbalancer.mapper.UserMapper;
import ivangoma.wlbalancer.model.User;
import ivangoma.wlbalancer.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    

    public UserResponseDTO createUser(UserRequestDTO request){

        if (repository.findByUsername(request.username()).isPresent()){
            throw new IllegalArgumentException("username already in use");
        }

        User user = userMapper.toEntity(request);
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = repository.save(user);
        return userMapper.toDTO(savedUser);
    }

    // Admin
    public void deleteUser(long id) {

        User user = repository.findById(id).orElseThrow(() -> new NoSuchElementException("User not found"));
        repository.delete(user);
    }

    @Transactional
    public List<UserResponseDTO> findAll() {
        
        List<User> users = repository.findAll();
        List<UserResponseDTO> response = new ArrayList<>();

        for(User u: users){
            response.add(userMapper.toDTO(u));
        }

        return response;
    }

    public UserResponseDTO findById(long id) {
        
        Optional<User> optUser = repository.findById(id);
        if(optUser.isEmpty()) throw new NoSuchElementException("User not found");
        return userMapper.toDTO(optUser.get());
    }

    public UserResponseDTO findByUsername(String username) {

        Optional<User> optUser = repository.findByUsername(username);
        if(optUser.isEmpty()) throw new UsernameNotFoundException("User not found");
        return userMapper.toDTO(optUser.get());
    }

    // Admin
    public void changePassword(long id, ChangePasswordDTO changePassword) {
        
        User user = repository.findById(id).orElseThrow(() -> new NoSuchElementException("User not found"));

        if (!passwordEncoder.matches(changePassword.oldPassword(), user.getPassword())) throw new BadCredentialsException("Incorrect old password");

        String encodedNewPassword = passwordEncoder.encode(changePassword.newPassword());
        user.setPassword(encodedNewPassword);
        repository.save(user);
    }

    // Admin
    public void changeUsername(long id, String newUsername) {
        
        User user = repository.findById(id).orElseThrow(() -> new NoSuchElementException("User not found"));
        if (repository.findByUsername(newUsername).isPresent()) throw new IllegalArgumentException("Username already exists");

        user.setUsername(newUsername);
        repository.save(user);
        
    }

    // Self
    @Transactional
    public void changePassword(ChangePasswordDTO changePassword) {
        
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = repository.findByUsername(username).orElseThrow(() -> new NoSuchElementException("User not found"));
        
        if (!passwordEncoder.matches(changePassword.oldPassword(), user.getPassword())) throw new BadCredentialsException("Invalid credentials");

        String encodedNewPassword = passwordEncoder.encode(changePassword.newPassword());
        user.setPassword(encodedNewPassword);
        repository.save(user);
    }

    // Self
    public AuthResponse changeUsername(String newUsername) {
        
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = repository.findByUsername(username).orElseThrow(() -> new NoSuchElementException("User not found"));
        
        if (repository.findByUsername(newUsername).isPresent()) throw new IllegalArgumentException("Username already exists");

        user.setUsername(newUsername);
        repository.save(user);
        
        return new AuthResponse(jwtService.generateToken(user));
    }
}
