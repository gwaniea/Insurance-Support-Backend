package apap.ti._5.Insurance_2306245466_be.restdto.statistics.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatisticsDTO {
    private long totalInsurancePlans;
    private long totalPolicies;
    private long totalClaims;
}