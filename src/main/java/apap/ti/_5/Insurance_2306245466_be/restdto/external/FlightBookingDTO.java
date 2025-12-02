package apap.ti._5.Insurance_2306245466_be.restdto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightBookingDTO {
    private String bookingCode;
    private String contactEmail;
    private String contactPhone;
    private Integer passengerCount;
    private Double totalPrice;
    private Integer bookingStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isDeleted;
    private String flightNumber;
    private String route;
    private String classType;
    private boolean canCancel;
}