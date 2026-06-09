package ivangoma.wlbalancer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ivangoma.wlbalancer.model.HouseholdMember;

@Repository
public interface HouseholdMemberRepository extends JpaRepository <HouseholdMember, Long>{

    boolean existsByUserIdAndHouseholdId(long currentUserId, Long householdId);


}
