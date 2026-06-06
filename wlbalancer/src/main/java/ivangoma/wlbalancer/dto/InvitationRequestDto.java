package ivangoma.wlbalancer.dto;

public record InvitationRequestDto(
    Long householdId,
    Long invited_user_id
) {}
