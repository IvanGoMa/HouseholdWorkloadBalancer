package ivangoma.wlbalancer.service;

import java.sql.Timestamp;
import java.time.Instant;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import ivangoma.wlbalancer.dto.InvitationRequestDto;
import ivangoma.wlbalancer.dto.InvitationResponseDto;
import ivangoma.wlbalancer.exception.AlreadyExistsException;
import ivangoma.wlbalancer.exception.InvalidInvitationException;
import ivangoma.wlbalancer.exception.ResourceNotFoundException;
import ivangoma.wlbalancer.mapper.InvitationMapper;
import ivangoma.wlbalancer.model.Household;
import ivangoma.wlbalancer.model.HouseholdInvitation;
import ivangoma.wlbalancer.model.HouseholdMember;
import ivangoma.wlbalancer.model.InvitationStatus;
import ivangoma.wlbalancer.model.Role;
import ivangoma.wlbalancer.model.User;
import ivangoma.wlbalancer.repository.HouseholdInvitationRepository;
import ivangoma.wlbalancer.repository.HouseholdMemberRepository;
import ivangoma.wlbalancer.repository.HouseholdRepository;
import ivangoma.wlbalancer.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service @RequiredArgsConstructor
public class InvitationService {

    private final HouseholdInvitationRepository repo;
    private final HouseholdMemberRepository membershipRepo;
    private final UserRepository userRepo;
    private final HouseholdRepository householdRepo;

    private final InvitationMapper invitationMapper;


    public InvitationResponseDto inviteUser(InvitationRequestDto req, long currentUserId){

        if (!membershipRepo.existsByUserIdAndHouseholdId(currentUserId, req.householdId()))
            throw new BadCredentialsException("You are not a member of this household");

        if (membershipRepo.existsByUserIdAndHouseholdId(req.invitedUserId(), req.householdId()))
            throw new AlreadyExistsException("The user already belongs to the household");
        
        User invitedUser = userRepo.findById(req.invitedUserId())
            .orElseThrow( () -> new ResourceNotFoundException("The user you are trying to invite doesn't exist"));
        
        User creator = userRepo.getReferenceById(currentUserId);
        Household household = householdRepo.getReferenceById(req.householdId());
        
        HouseholdInvitation invitation = new HouseholdInvitation(household, invitedUser, creator);
        HouseholdInvitation savedInvitation = repo.save(invitation);

        return invitationMapper.toDto(savedInvitation);
    }

    @Transactional
    public InvitationResponseDto acceptInvitation(String token, long currentUserId){
        
        User currentUser = userRepo.findById(currentUserId).orElseThrow(() -> new ResourceNotFoundException("Your user no longer exists"));
        HouseholdInvitation invitation = repo.findByToken(token).orElseThrow(() -> new ResourceNotFoundException("Invitation not found"));
        Household household = invitation.getHousehold();

        if (!invitation.getInvitedUser().equals(currentUser))
            throw new BadCredentialsException("You weren't invited to join this household");

        if (invitation.getInvitationStatus() != InvitationStatus.PENDING)
            throw new InvalidInvitationException("This invitation has already been used");

        if (invitation.getExpiresAt() != null && invitation.getExpiresAt().before(Timestamp.from(Instant.now())))
            throw new InvalidInvitationException("This invitation has expired");

        HouseholdMember membership = new HouseholdMember(currentUser, household, Role.USER);
        membershipRepo.save(membership);

        invitation.setInvitationStatus(InvitationStatus.ACCEPTED);

        return invitationMapper.toDto(invitation);
    }
}
