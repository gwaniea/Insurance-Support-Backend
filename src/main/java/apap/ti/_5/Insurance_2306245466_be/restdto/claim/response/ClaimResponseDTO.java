package apap.ti._5.Insurance_2306245466_be.restdto.claim.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClaimResponseDTO {
    private String id;
    private String status;
    private String proof;
    private String rejectionReason;
    private String rejectionDescription;
    private LocalDateTime rejectionTimestamp;
    private String acceptedNote;
    private LocalDateTime acceptedTimestamp;
    private String orderedPlanId;
    private Integer daysSinceClaimed;
    private String planName;
}
