package apap.ti._5.Insurance_2306245466_be.restdto.claim.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClaimRejectDTO {
    @NotBlank(message = "Id klaim tidak boleh kosong.")
    private String id;

    @NotBlank(message = "Deskripsi penolakan tidak boleh kosong.")
    private String rejectionDescription;

    @NotBlank(message = "Alasan penolakan tidak boleh kosong.")
    private String rejectionReason;

}
