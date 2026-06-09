package ivangoma.wlbalancer.model;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
@Entity(name="users")
public class User implements UserDetails{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @CreationTimestamp
    @Column(updatable = false)
    private Timestamp createdAt;

    @UpdateTimestamp
    private Timestamp updatedAt;

    @OneToMany(mappedBy = "user")
    private List<HouseholdMember> memberOf;

    @OneToMany(mappedBy = "assignedTo")
    private List<TaskOccurrence> assignedTasks;

    @OneToMany(mappedBy = "completedBy")
    private List<TaskCompleted> completedTasks;

    @OneToMany(mappedBy = "createdBy")
    private List<HouseholdInvitation> createdInvitations;

    @OneToMany(mappedBy = "invitedUser")
    private List<HouseholdInvitation> receivedInvitations;

    @Enumerated(EnumType.STRING)
    private Role role;


    public User(String username, String password, Timestamp createdAt, Timestamp updatedAt){
        this.username = username;
        this.password = password;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @Override
    public String getPassword() {
        return password;
    }

   
    @Override
    public String getUsername() {
        return username;
    }


    public void addAssignedTask(TaskOccurrence task) {
        assignedTasks.add(task);
        task.setAssignedTo(this);
    }

    public void removeAssignedTask(TaskOccurrence task) {
        assignedTasks.remove(task);
        task.setAssignedTo(null);
    }

    public void addCompletedTask(TaskCompleted task) {
        completedTasks.add(task);
        task.setCompletedBy(this);
    }

    public void removeCompletedTask(TaskCompleted task) {
        completedTasks.remove(task);
        task.setCompletedBy(null);
    }

    public void addMembership(HouseholdMember membership) {
        memberOf.add(membership);
        membership.setUser(this);
    }

    public void removeMembership(HouseholdMember membership) {
        memberOf.remove(membership);
        membership.setUser(null);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override public boolean isAccountNonExpired(){ return true; }
    @Override public boolean isAccountNonLocked(){ return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled(){ return true; }

    
}
