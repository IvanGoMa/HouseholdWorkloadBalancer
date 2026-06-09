package ivangoma.wlbalancer.mapper;

import org.springframework.stereotype.Component;

import ivangoma.wlbalancer.dto.InvitationResponseDto;
import ivangoma.wlbalancer.model.HouseholdInvitation;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Component
public class InvitationMapper {

    private final UserMapper userMapper;
    private final HouseholdMapper householdMapper;

    public InvitationResponseDto toDto (HouseholdInvitation entity){

        return new InvitationResponseDto(
            entity.getToken(),
            entity.getInvitationStatus(),
            entity.getExpiresAt(),
            householdMapper.toSummary(entity.getHousehold()),
            userMapper.toDto(entity.getInvitedUser()),
            userMapper.toDto(entity.getCreatedBy())
        );
    }
}
