package apap.ti._5.Insurance_2306245466_be.restdto.support.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateSupportTicketStatusDTO {

    @NotBlank(message = "Status tidak boleh kosong")
    @Pattern(regexp = "^(In Progress|Closed)$", message = "Status hanya boleh 'In Progress' atau 'Closed'")
    private String status;
}