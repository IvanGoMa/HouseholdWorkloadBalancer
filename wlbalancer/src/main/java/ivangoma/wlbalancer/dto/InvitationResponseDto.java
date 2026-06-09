package ivangoma.wlbalancer.dto;

import java.sql.Timestamp;

import ivangoma.wlbalancer.model.InvitationStatus;

public record InvitationResponseDto(
    String token,
    InvitationStatus status,
    Timestamp expiresAt,
    HouseholdSummaryDto household,
    UserResponseDto invitedUser,
    UserResponseDto createdBy
    
) {}
