package ivangoma.wlbalancer.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ivangoma.wlbalancer.dto.InvitationRequestDto;
import ivangoma.wlbalancer.dto.InvitationResponseDto;
import ivangoma.wlbalancer.model.User;
import ivangoma.wlbalancer.service.InvitationService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController @RequiredArgsConstructor
@RequestMapping("/api/invitation")
public class InvitationController {

    private final InvitationService service;

    @PostMapping()
    public ResponseEntity<?> invite(@AuthenticationPrincipal User currentUser, @RequestBody InvitationRequestDto req) {
        
        InvitationResponseDto invitation = service.inviteUser(req, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(invitation);
    }

    @PatchMapping("/{token}")
    public ResponseEntity<?> acceptInvitation(@AuthenticationPrincipal User currentUser, @PathVariable String token){

        InvitationResponseDto invitation = service.acceptInvitation(token, currentUser.getId());
        return ResponseEntity.ok(invitation);
    }
    

}
