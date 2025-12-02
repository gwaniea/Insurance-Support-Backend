package apap.ti._5.Insurance_2306245466_be.restdto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccommodationDTO {
    // Menyesuaikan dengan BookingResponseDTO dari Accommodation BE
    private String bookingID;
    private String propertyID;
    private String propertyName;
    private String roomID;
    private String roomName;
    private LocalDateTime checkinDate;
    private LocalDateTime checkoutDate;
    private Integer totalDays;
    private Integer totalPrice;
    private Integer status;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private UUID customerID;
}


