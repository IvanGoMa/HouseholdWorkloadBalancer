package ivangoma.wlbalancer.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor
@Entity
public class Household {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @CreationTimestamp
    @Column(updatable = false)
    private Timestamp createdAt;

    @UpdateTimestamp
    private Timestamp updatedAt;

    @OneToMany(mappedBy = "household")
    private List<HouseholdMember> members = new ArrayList<>();

    @OneToMany(mappedBy = "household")
    private List<TaskOccurrence> taskOccurrences = new ArrayList<>();

    @OneToMany(mappedBy = "household")
    private List<RecurringTask> recurringTasks = new ArrayList<>();

    @OneToMany(mappedBy = "household")
    private List<HouseholdInvitation> invitations = new ArrayList<>();

    public void addMember(HouseholdMember member) {
        members.add(member);
        member.setHousehold(this);
    }

    public void removeMember(HouseholdMember member) {
        members.remove(member);
        member.setHousehold(null);
    }

    public void addTaskOccurrence(TaskOccurrence taskOcurrence) {
        taskOccurrences.add(taskOcurrence);
        taskOcurrence.setHousehold(this);
    }

    public void removeTaskOccurrence(TaskOccurrence taskOcurrence) {
        taskOccurrences.remove(taskOcurrence);
        taskOcurrence.setHousehold(null);
    }

    public void addRecurringTask(RecurringTask recurringTask) {
        recurringTasks.add(recurringTask);
        recurringTask.setHousehold(this);
    }

    public void removeRecurringTask(RecurringTask recurringTask) {
        recurringTasks.remove(recurringTask);
        recurringTask.setHousehold(null);
    }
}