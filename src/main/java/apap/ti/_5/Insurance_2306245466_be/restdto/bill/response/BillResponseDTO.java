package apap.ti._5.Insurance_2306245466_be.restdto.bill.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BillResponseDTO {
    private String billId;
    private String status;
}