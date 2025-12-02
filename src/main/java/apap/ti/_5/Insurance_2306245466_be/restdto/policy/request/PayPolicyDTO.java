package apap.ti._5.Insurance_2306245466_be.restdto.policy.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PayPolicyDTO {
    @NotBlank(message = "Id Policy tidak boleh kosong")
    private String policyId;
}
