package ivangoma.wlbalancer.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import ivangoma.wlbalancer.dto.HouseholdRequestDto;
import ivangoma.wlbalancer.dto.HouseholdSummaryDto;
import ivangoma.wlbalancer.exception.ResourceNotFoundException;
import ivangoma.wlbalancer.mapper.HouseholdMapper;
import ivangoma.wlbalancer.model.Household;
import ivangoma.wlbalancer.model.User;
import ivangoma.wlbalancer.repository.HouseholdRepository;
import ivangoma.wlbalancer.repository.UserRepository;
import lombok.RequiredArgsConstructor;


@Service @RequiredArgsConstructor
public class HouseholdService {

    private final HouseholdRepository repo;
    private final HouseholdMapper mapper;
    private final UserRepository userRepo;

    public List<HouseholdSummaryDto> findAllMyHouseholds(long currentUserId){
        
        User currentUser = userRepo.findById(currentUserId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<Household> households = repo.findByUser(currentUser);
        List<HouseholdSummaryDto> response = new ArrayList<>();

        for(Household h: households){
            response.add(mapper.toSummary(h));
        }

        return response;
    }

    public HouseholdSummaryDto createHousehold(long currentUserId, HouseholdRequestDto req){

        User currentUser = userRepo.findById(currentUserId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Household household = mapper.toEntity(req);

        household.addMember(currentUser);
        Household savedHousehold = repo.save(household);

        return mapper.toSummary(savedHousehold);
    }

}
