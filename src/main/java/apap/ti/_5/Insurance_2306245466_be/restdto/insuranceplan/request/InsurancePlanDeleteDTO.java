package apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InsurancePlanDeleteDTO {
    @NotBlank(message = "Id plan tidak boleh kosong.")
    private String Id;
}
