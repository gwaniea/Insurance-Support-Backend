package apap.ti._5.Insurance_2306245466_be.restdto.support.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateTicketMessageDTO {
    @NotBlank(message = "Isi pesan tidak boleh kosong")
    private String messageBody;
}