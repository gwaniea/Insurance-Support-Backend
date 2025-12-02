package apap.ti._5.Insurance_2306245466_be.restdto.policy.response;

import java.time.LocalDate;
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
public class PolicyResponseDTO {
    private String id;
    private String bookingId;
    private String userId;
    private LocalDate startDate;
    private String status;
    private ServiceEnum service;
    private Integer totalCoverage;
    private Integer totalPrice;
    private List<String> orderedPlansId;
    private String createdAt;
    private String updatedAt;
    private Integer plansAmount;
}
