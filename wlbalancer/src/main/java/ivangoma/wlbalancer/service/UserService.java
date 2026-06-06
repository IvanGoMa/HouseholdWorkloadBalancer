package ivangoma.wlbalancer.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ivangoma.wlbalancer.config.JwtService;
import ivangoma.wlbalancer.dto.AuthResponseDto;
import ivangoma.wlbalancer.dto.ChangePasswordDto;
import ivangoma.wlbalancer.dto.UserRequestDto;
import ivangoma.wlbalancer.dto.UserResponseDto;
import ivangoma.wlbalancer.exception.AlreadyExistsException;
import ivangoma.wlbalancer.exception.ResourceNotFoundException;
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

    

    public UserResponseDto createUser(UserRequestDto request){

        if (repository.findByUsername(request.username()).isPresent()){
            throw new AlreadyExistsException("username already in use");
        }

        User user = userMapper.toEntity(request);
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = repository.save(user);
        return userMapper.toDTO(savedUser);
    }

    // Admin
    public void deleteUser(long id) {

        User user = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        repository.delete(user);
    }

    @Transactional
    public List<UserResponseDto> findAll() {
        
        List<User> users = repository.findAll();
        List<UserResponseDto> response = new ArrayList<>();

        for(User u: users){
            response.add(userMapper.toDTO(u));
        }

        return response;
    }

    public UserResponseDto findById(long id) {
        
        Optional<User> optUser = repository.findById(id);
        if(optUser.isEmpty()) throw new ResourceNotFoundException("User not found");
        return userMapper.toDTO(optUser.get());
    }

    public UserResponseDto findByUsername(String username) {

        Optional<User> optUser = repository.findByUsername(username);
        if(optUser.isEmpty()) throw new ResourceNotFoundException("User not found");
        return userMapper.toDTO(optUser.get());
    }

    // Admin
    public void changePassword(long id, ChangePasswordDto changePassword) {
        
        User user = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(changePassword.oldPassword(), user.getPassword())) throw new BadCredentialsException("Incorrect old password");

        String encodedNewPassword = passwordEncoder.encode(changePassword.newPassword());
        user.setPassword(encodedNewPassword);
        repository.save(user);
    }

    // Admin
    public void changeUsername(long id, String newUsername) {
        
        User user = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (repository.findByUsername(newUsername).isPresent()) throw new AlreadyExistsException("Username already exists");

        user.setUsername(newUsername);
        repository.save(user);
        
    }

    // Self
    @Transactional
    public void changePassword(ChangePasswordDto changePassword, User currentUser) {
        
        if (!passwordEncoder.matches(changePassword.oldPassword(), currentUser.getPassword())) throw new BadCredentialsException("Invalid credentials");

        String encodedNewPassword = passwordEncoder.encode(changePassword.newPassword());
        currentUser.setPassword(encodedNewPassword);
        repository.save(currentUser);
    }

    // Self
    public AuthResponseDto changeUsername(String newUsername, User currentUser) {  
        
        if (repository.findByUsername(newUsername).isPresent()) throw new AlreadyExistsException("Username already exists");

        currentUser.setUsername(newUsername);
        repository.save(currentUser);
        
        return new AuthResponseDto(jwtService.generateToken(currentUser));
    }
}
