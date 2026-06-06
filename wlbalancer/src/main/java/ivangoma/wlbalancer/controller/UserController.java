package ivangoma.wlbalancer.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ivangoma.wlbalancer.dto.ChangePasswordDTO;
import ivangoma.wlbalancer.dto.UserRequestDTO;
import ivangoma.wlbalancer.dto.UserResponseDTO;
import ivangoma.wlbalancer.model.User;
import ivangoma.wlbalancer.service.UserService;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;



@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService service;

    public UserController(UserService service){
        this.service = service;
    }


    @PostMapping()
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(@Valid @RequestBody UserRequestDTO user) {
  
        UserResponseDTO response = service.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);         
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id){

        service.deleteUser(id);
        return ResponseEntity.ok("Deleted user with id: " + id);
    }

    @GetMapping()
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllUsers() {

        List<UserResponseDTO> users = service.findAll();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {

        UserResponseDTO user = service.findById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<?> getUserByUsername(@PathVariable String username) {

        UserResponseDTO user = service.findByUsername(username);
        return ResponseEntity.ok(user);
    }
    
    @PatchMapping("/password/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> changePassword(@PathVariable long id, @RequestBody ChangePasswordDTO changePassword){

        service.changePassword(id, changePassword);
        return ResponseEntity.ok("Password changed");
    }

    @PatchMapping("/username/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> changeUsername(@PathVariable Long id, @RequestBody String newUsername){

        service.changeUsername(id, newUsername);
        return ResponseEntity.ok("Username changed");
    }

    @PatchMapping("/password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordDTO changePassword, @AuthenticationPrincipal User currentUser){

        service.changePassword(changePassword, currentUser);
        return ResponseEntity.ok("Password changed");
    }
    

    @PatchMapping("/username")
    public ResponseEntity<?> changePassword(@RequestBody String newUsername, @AuthenticationPrincipal User currentUser){

        return ResponseEntity.ok(service.changeUsername(newUsername, currentUser));
    }

}
