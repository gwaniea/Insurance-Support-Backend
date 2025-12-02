package apap.ti._5.Insurance_2306245466_be.restdto.support.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupportTicketDetailResponseDTO {
    private UUID id;
    private String userId;
    private String subject;
    private String status;
    private String externalServiceSource;
    private String externalBookingId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<TicketMessageResponseDTO> messages;

    private List<SupportProgressResponseDTO> progressHistory;

    private Object bookingInfo;
}