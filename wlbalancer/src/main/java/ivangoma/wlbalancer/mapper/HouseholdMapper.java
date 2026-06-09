package ivangoma.wlbalancer.mapper;

import org.springframework.stereotype.Component;

import ivangoma.wlbalancer.dto.HouseholdRequestDto;
import ivangoma.wlbalancer.dto.HouseholdSummaryDto;
import ivangoma.wlbalancer.model.Household;

@Component
public class HouseholdMapper {

    public HouseholdSummaryDto toSummary(Household household){
        return new HouseholdSummaryDto(household.getId(), household.getName());
    }

    public Household toEntity(HouseholdRequestDto dto){
        Household entity = new Household();
        entity.setName(dto.name());
        return entity;
    }

}
