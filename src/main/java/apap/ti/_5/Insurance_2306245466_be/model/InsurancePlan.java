package apap.ti._5.Insurance_2306245466_be.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "InsurancePlan")
public class InsurancePlan {
    @Id
    private String id;

    @Column(name = "providerId", nullable = false)
    private String providerId;

    @Column(name = "planName", nullable = false)
    private String planName;

    @Column(name = "price", nullable = false)
    private Integer price;

    @Column(name = "coverage", nullable = false)
    private Integer coverage;

    @Column(name = "coverageDetails", nullable = false, columnDefinition = "TEXT")
    private String coverageDetails;

    @Column(name = "applicableService", nullable = false)
    private List<ServiceEnum> applicableService;

    @Column(name = "expiredByDays", nullable = false)
    private Integer expiredByDays;

    @OneToMany(mappedBy = "insurancePlan", fetch = FetchType.LAZY)
    private List<OrderedPlan> orderedPlans;

    @Column(name = "createdAt")
    private LocalDateTime createdAt;

    @Column(name = "updatedAt")
    private LocalDateTime updatedAt;

    @Column(name = "deletedAt")
    private LocalDateTime deletedAt;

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
