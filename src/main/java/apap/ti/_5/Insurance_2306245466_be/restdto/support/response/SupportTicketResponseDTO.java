package apap.ti._5.Insurance_2306245466_be.restdto.support.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupportTicketResponseDTO {
    private String id;
    private String userId;
    private String subject;
    private String status;
    private String externalServiceSource;
    private String externalBookingId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}