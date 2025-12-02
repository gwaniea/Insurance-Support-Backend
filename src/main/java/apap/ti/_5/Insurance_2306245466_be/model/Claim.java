package apap.ti._5.Insurance_2306245466_be.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(name = "Claim")
public class Claim {
    @Id
    private String id;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "proof", nullable = false)
    private String proof;

    @Column(name = "rejectionReason")
    private String rejectionReason;

    @Column(name = "rejectionDescription")
    private String rejectionDescription;

    @Column(name = "rejectionTimestamp")
    private LocalDateTime rejectionTimestamp;

    @Column(name = "acceptedNote")
    private String acceptedNote;

    @Column(name = "acceptedTimestamp")
    private LocalDateTime acceptedTimestamp;

    @ManyToOne
    @JoinColumn(name = "orderedPlan_id", referencedColumnName = "id")
    private OrderedPlan orderedPlan;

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
