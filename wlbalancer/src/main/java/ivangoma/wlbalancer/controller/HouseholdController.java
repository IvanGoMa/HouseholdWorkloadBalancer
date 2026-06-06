package ivangoma.wlbalancer.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ivangoma.wlbalancer.dto.HouseholdRequestDto;
import ivangoma.wlbalancer.dto.HouseholdSummaryDto;
import ivangoma.wlbalancer.model.User;
import ivangoma.wlbalancer.service.HouseholdService;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController @RequiredArgsConstructor
@RequestMapping("/api/household")
public class HouseholdController {

    private final HouseholdService service;

    @GetMapping()
    public ResponseEntity<?> getMyHouseholds(@AuthenticationPrincipal User currentUser) {
        
        List<HouseholdSummaryDto> households = service.findAllMyHouseholds(currentUser.getId());
        return ResponseEntity.ok(households);
    }

    @PostMapping()
    public ResponseEntity<?> createHousehold(@AuthenticationPrincipal User currentUser, @RequestBody HouseholdRequestDto req) {
        
        HouseholdSummaryDto household = service.createHousehold(currentUser.getId(), req);
        return ResponseEntity.status(HttpStatus.CREATED).body(household);
    }
    
    
    
}
