package apap.ti._5.Insurance_2306245466_be.restdto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RentalBookingDTO {
    private String id;
    private VehicleInfoDTO vehicle;
    private String pickUpTime;
    private String dropOffTime;
    private String pickUpLocation;
    private String dropOffLocation;
    private String status;
    private String totalPrice;
    private boolean includeDriver;
    private String createdAt;
}
