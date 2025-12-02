package apap.ti._5.Insurance_2306245466_be.restdto.bill.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BillCallbackDTO {
    private String billId;
    private String externalId;
    private String status;
}