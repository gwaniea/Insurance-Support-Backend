package apap.ti._5.Insurance_2306245466_be.restdto.bill.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateBillRequestDTO {
    private String customerId;
    private String serviceName;
    private String serviceReferenceId;
    private String description;
    private Long amount;
}