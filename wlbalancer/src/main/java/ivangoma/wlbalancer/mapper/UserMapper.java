package ivangoma.wlbalancer.mapper;

import java.sql.Timestamp;

import org.springframework.stereotype.Component;

import ivangoma.wlbalancer.dto.UserRequestDto;
import ivangoma.wlbalancer.dto.UserResponseDto;
import ivangoma.wlbalancer.model.User;

@Component
public class UserMapper {

    public User toEntity (UserRequestDto dto){
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return new User(dto.username(), dto.password(), now, now);
    }

    public UserResponseDto toDto (User user){
        return new UserResponseDto(user.getId(), user.getUsername());
    }
}
