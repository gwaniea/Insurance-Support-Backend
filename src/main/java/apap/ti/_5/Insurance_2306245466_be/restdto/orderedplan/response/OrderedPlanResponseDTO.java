package apap.ti._5.Insurance_2306245466_be.restdto.orderedplan.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderedPlanResponseDTO {
    private String id;
    private String status;
    private String expiredDate;
    private String insurancePlanId;
    private String policyId;
    private List<String> claimsId;
    private String createdAt;
    private String updatedAt;
    private boolean isExpired;
}
