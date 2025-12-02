package apap.ti._5.Insurance_2306245466_be.restdto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleInfoDTO {
    private String id;
    private String vendorName;
    private String type;
    private String brand;
    private String model;
    private String licensePlate;
    private double price;
    private String status;
}