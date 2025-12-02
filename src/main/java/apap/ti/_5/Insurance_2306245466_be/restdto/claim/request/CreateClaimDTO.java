package apap.ti._5.Insurance_2306245466_be.restdto.claim.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateClaimDTO {
    @NotBlank(message = "Ordered Plan ID tidak boleh kosong")
    private String orderedPlanId;

    @NotBlank(message = "Bukti klaim tidak boleh kosong")
    private String proof;
}
