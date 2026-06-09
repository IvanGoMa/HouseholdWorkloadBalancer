package ivangoma.wlbalancer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import ivangoma.wlbalancer.config.JwtService;
import ivangoma.wlbalancer.dto.UserRequestDto;
import ivangoma.wlbalancer.dto.UserResponseDto;
import ivangoma.wlbalancer.mapper.UserMapper;
import ivangoma.wlbalancer.model.User;
import ivangoma.wlbalancer.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    
    @Mock
    private UserRepository repo;

    private UserMapper mapper = new UserMapper();

    
    private PasswordEncoder encoder = new BCryptPasswordEncoder();

    private JwtService jwtService = new JwtService();

    private UserService service;

    @BeforeEach
    void setUp(){
        service = new UserService(mapper, repo, encoder, jwtService);
    }

    @SuppressWarnings("null")
    @Test
    void shouldCreateUser() {
        UserRequestDto request = new UserRequestDto("ivan", "pass");
        User savedUser = mapper.toEntity(request);
        savedUser.setId(1l);
        when(repo.save(any())).thenReturn(savedUser);
        UserResponseDto response = new UserResponseDto(1l,"ivan");

        assertEquals(response,service.createUser(request));
    }

    @Test
    void shouldThrowUsernameAlreadyExists() {

        when(repo.findByUsername("ivan")).thenReturn(Optional.of(new User()));
        UserRequestDto request = new UserRequestDto("ivan", "pass");

        assertThrows(IllegalArgumentException.class, () ->  service.createUser(request));
    }
}