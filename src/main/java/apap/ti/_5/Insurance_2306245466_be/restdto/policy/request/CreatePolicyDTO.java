package apap.ti._5.Insurance_2306245466_be.restdto.policy.request;

import apap.ti._5.Insurance_2306245466_be.model.ServiceEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreatePolicyDTO {
    @NotNull(message = "Service tidak boleh kosong.")
    private ServiceEnum service;

    @NotBlank(message = "Booking ID tidak boleh kosong.")
    private String bookingId;

    @NotNull(message = "Insurance Plan ID tidak boleh kosong.")
    private List<String> insurancePlanId;
}
