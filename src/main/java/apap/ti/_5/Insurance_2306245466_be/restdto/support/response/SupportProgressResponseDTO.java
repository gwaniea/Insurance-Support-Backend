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
public class SupportProgressResponseDTO {
    private UUID id;
    private String text;
    private String role;
    private String userId;
    private String userName;
    private LocalDateTime createdAt;
}