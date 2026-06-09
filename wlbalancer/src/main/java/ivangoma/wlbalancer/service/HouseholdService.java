package ivangoma.wlbalancer.service;

import org.springframework.stereotype.Service;

import ivangoma.wlbalancer.dto.HouseholdRequestDto;
import ivangoma.wlbalancer.dto.HouseholdSummaryDto;
import ivangoma.wlbalancer.exception.ResourceNotFoundException;
import ivangoma.wlbalancer.mapper.HouseholdMapper;
import ivangoma.wlbalancer.model.Household;
import ivangoma.wlbalancer.model.HouseholdMember;
import ivangoma.wlbalancer.model.Role;
import ivangoma.wlbalancer.model.User;
import ivangoma.wlbalancer.repository.HouseholdMemberRepository;
import ivangoma.wlbalancer.repository.HouseholdRepository;
import ivangoma.wlbalancer.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;


@Service @RequiredArgsConstructor
public class HouseholdService {

    private final HouseholdRepository repo;
    private final HouseholdMapper mapper;
    private final UserRepository userRepo;
    private final HouseholdMemberRepository membershipRepo;

    /*
    public List<HouseholdSummaryDto> findAllMyHouseholds(long currentUserId){
        
        User currentUser = userRepo.findById(currentUserId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<Household> households = repo.findByUser(currentUser);
        List<HouseholdSummaryDto> response = new ArrayList<>();

        for(Household h: households){
            response.add(mapper.toSummary(h));
        }

        return response;
    }
        */

    @Transactional
    public HouseholdSummaryDto createHousehold(long currentUserId, HouseholdRequestDto req){

        User currentUser = userRepo.findById(currentUserId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Household household = mapper.toEntity(req);

        Household savedHousehold = repo.save(household);
        HouseholdMember membership = new HouseholdMember(currentUser, savedHousehold, Role.ADMIN);
        membershipRepo.save(membership);

        return mapper.toSummary(savedHousehold);
    }

}
