package ivangoma.wlbalancer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;

import ivangoma.wlbalancer.exception.InvalidInvitationException;
import ivangoma.wlbalancer.mapper.HouseholdMapper;
import ivangoma.wlbalancer.mapper.InvitationMapper;
import ivangoma.wlbalancer.mapper.UserMapper;
import ivangoma.wlbalancer.model.Household;
import ivangoma.wlbalancer.model.HouseholdInvitation;
import ivangoma.wlbalancer.model.InvitationStatus;
import ivangoma.wlbalancer.model.User;
import ivangoma.wlbalancer.repository.HouseholdInvitationRepository;
import ivangoma.wlbalancer.repository.HouseholdMemberRepository;
import ivangoma.wlbalancer.repository.HouseholdRepository;
import ivangoma.wlbalancer.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class InvitationServiceTest {

    @Mock
    private HouseholdInvitationRepository repo;

    @Mock
    private HouseholdMemberRepository membershipRepo;

    @Mock
    private UserRepository userRepo;
    @Mock
    private HouseholdRepository householdRepo;

    private final InvitationMapper invitationMapper = new InvitationMapper(new UserMapper(), new HouseholdMapper());

    private InvitationService service;

    @BeforeEach
    void setUp(){
        service = new InvitationService(repo, membershipRepo, userRepo, householdRepo, invitationMapper);
    }

    // --- Accept invitation ---

    @Test
    void userNotInvited_shouldThrowBadCredentials(){

        long currentUserId = 1L;
        long invitedUserId = 2L;

        User currentUser = new User();
        User invitedUser = new User();

        String token = "a";
        Household household = new Household();
        
        invitedUser.setId(invitedUserId);
        HouseholdInvitation invitation = new HouseholdInvitation(1L, token, InvitationStatus.PENDING, Timestamp.from(Instant.now()), null, household, invitedUser, null);

        when(userRepo.findById(currentUserId)).thenReturn(Optional.of(currentUser));
        when(repo.findByToken(token)).thenReturn(Optional.of(invitation));

        Exception ex = assertThrows(BadCredentialsException.class, () -> service.acceptInvitation(token, currentUserId));
        assertEquals(InvitationStatus.PENDING, invitation.getInvitationStatus());
        assertEquals("You weren't invited to join this household", ex.getMessage());
        verify(membershipRepo, never()).save(any());
    }

    @Test
    void statusNotPending_shouldThrowInvalidInvitation(){

        User currentUser = new User();
        long currentUserId = 1L;
        currentUser.setId(currentUserId);

        HouseholdInvitation invitation = new HouseholdInvitation();
        String token = "a";
        invitation.setToken(token);
        invitation.setInvitedUser(currentUser);
        invitation.setInvitationStatus(InvitationStatus.ACCEPTED);
        
        when(userRepo.findById(currentUserId)).thenReturn(Optional.of(currentUser));
        when(repo.findByToken(token)).thenReturn(Optional.of(invitation));

        Exception ex = assertThrows(InvalidInvitationException.class, () -> service.acceptInvitation(token, currentUserId));
        assertEquals("This invitation has already been used", ex.getMessage());
        verify(membershipRepo, never()).save(any());
    }

    @Test
    void expiredInvitation_shouldThrowInvalidInvitation(){

        User currentUser = new User();
        long currentUserId = 1L;
        currentUser.setId(currentUserId);

        HouseholdInvitation invitation = new HouseholdInvitation();
        String token = "a";
        invitation.setToken(token);
        invitation.setInvitedUser(currentUser);
        invitation.setInvitationStatus(InvitationStatus.PENDING);
        invitation.setExpiresAt(Timestamp.from(Instant.now().minusSeconds(1)));
        
        when(userRepo.findById(currentUserId)).thenReturn(Optional.of(currentUser));
        when(repo.findByToken(token)).thenReturn(Optional.of(invitation));

        Exception ex = assertThrows(InvalidInvitationException.class, () -> service.acceptInvitation(token, currentUserId));
        assertEquals("This invitation has expired", ex.getMessage());
        verify(membershipRepo, never()).save(any());
    }

    @Test
    void correctInvitation_shouldCreateMembership(){
        User currentUser = new User();
        long currentUserId = 1L;
        currentUser.setId(currentUserId);

        HouseholdInvitation invitation = new HouseholdInvitation();
        String token = "a";
        invitation.setToken(token);
        invitation.setInvitedUser(currentUser);
        invitation.setInvitationStatus(InvitationStatus.PENDING);
        invitation.setExpiresAt(Timestamp.from(Instant.now().plusSeconds(1)));

        Household household = new Household();
        household.setId(1L);
        household.setName("test");
        invitation.setHousehold(household);

        User creator = new User();
        creator.setId(2L);
        creator.setUsername("test");
        invitation.setCreatedBy(creator);
        
        when(userRepo.findById(currentUserId)).thenReturn(Optional.of(currentUser));
        when(repo.findByToken(token)).thenReturn(Optional.of(invitation));

        service.acceptInvitation(token, currentUserId);
        verify(membershipRepo).save(argThat(m -> m.getUser(). equals(currentUser)));
        
    }


}
