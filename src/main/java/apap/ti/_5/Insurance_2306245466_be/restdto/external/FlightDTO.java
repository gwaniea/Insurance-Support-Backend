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
public class FlightDTO {

    private String airlineId;

    private String flightNumber;
    private Integer status;
    private String originAirportCode;
    private String destinationAirportCode;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String duration;
    private String airlineName;
    private String airplaneModel;
    private Integer airplaneSeatCapacity;
    private String terminal;
    private String gate;
    private Integer baggageAllowance;
    private String facilities;
    private boolean isDeleted;
}