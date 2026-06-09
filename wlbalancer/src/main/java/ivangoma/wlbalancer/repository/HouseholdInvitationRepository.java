package ivangoma.wlbalancer.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ivangoma.wlbalancer.model.HouseholdInvitation;

@Repository
public interface HouseholdInvitationRepository extends JpaRepository<HouseholdInvitation, Long>{

    Optional<HouseholdInvitation> findByToken(String token);

}
