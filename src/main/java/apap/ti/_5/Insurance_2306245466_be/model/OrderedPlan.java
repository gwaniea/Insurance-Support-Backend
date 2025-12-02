package apap.ti._5.Insurance_2306245466_be.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "OrderedPlan")
public class OrderedPlan {
    @Id
    private String id;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "expiredDate", nullable = false)
    private LocalDate expiredDate;

    @ManyToOne
    @JoinColumn(name = "insurancePlan_id", referencedColumnName = "id")
    private InsurancePlan insurancePlan;

    @ManyToOne
    @JoinColumn(name = "policy_id", referencedColumnName = "id")
    private Policy policy;

    @OneToMany(mappedBy = "orderedPlan", fetch = FetchType.LAZY)
    private List<Claim> claims;

    @Column(name = "createdAt")
    private LocalDateTime createdAt;

    @Column(name = "updatedAt")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
