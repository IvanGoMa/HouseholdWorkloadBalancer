package ivangoma.wlbalancer.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ivangoma.wlbalancer.model.Household;
import ivangoma.wlbalancer.model.User;

@Repository
public interface HouseholdRepository extends JpaRepository <Household, Long>{

    List<Household> findByUser(User currentUser);

}
