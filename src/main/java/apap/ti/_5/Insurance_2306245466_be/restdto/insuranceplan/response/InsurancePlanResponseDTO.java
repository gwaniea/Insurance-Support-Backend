package apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.response;

import java.util.List;

import apap.ti._5.Insurance_2306245466_be.model.ServiceEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InsurancePlanResponseDTO {
    private String id;
    private String providerId;
    private String planName;
    private Integer price;
    private Integer coverage;
    private String coverageDetails;
    private List<ServiceEnum> applicableService;
    private Integer expiredByDays;
    private List<String> orderedPlansId;
    private String createdAt;
    private String updatedAt;
}
