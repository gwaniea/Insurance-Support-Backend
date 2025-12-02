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
@Table(name = "Policy")
public class Policy {
    @Id
    private String id;

    @Column(name = "billId")
    private String billId;

    @Column(name = "bookingId")
    private String bookingId;

    @Column(name = "userId")
    private String userId;

    @Column(name = "startDate")
    private LocalDate startDate;

    @Column(name = "status")
    private String status;

    @Column(name = "service")
    private ServiceEnum service;

    @Column(name = "totalCoverage")
    private Integer totalCoverage;

    @Column(name = "totalPrice")
    private Integer totalPrice;

    @OneToMany(mappedBy = "policy")
    private List<OrderedPlan> orderedPlans;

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
