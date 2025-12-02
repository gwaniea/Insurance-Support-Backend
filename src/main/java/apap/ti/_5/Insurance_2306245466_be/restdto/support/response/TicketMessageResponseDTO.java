package apap.ti._5.Insurance_2306245466_be.restdto.support.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TicketMessageResponseDTO {
    private UUID id;
    private String senderId;
    private String senderName;
    private String messageBody;
    private LocalDateTime createdAt;
}