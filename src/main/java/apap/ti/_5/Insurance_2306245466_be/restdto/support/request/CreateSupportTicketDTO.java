package apap.ti._5.Insurance_2306245466_be.restdto.support.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateSupportTicketDTO {
    @NotBlank(message = "Subject tidak boleh kosong")
    private String subject;

    @NotBlank(message = "External Service Source tidak boleh kosong")
    private String externalServiceSource;

    @NotBlank(message = "External Booking ID tidak boleh kosong")
    private String externalBookingId;

    @NotBlank(message = "Pesan awal tidak boleh kosong")
    private String messageBody;
}