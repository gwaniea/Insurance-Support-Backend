package apap.ti._5.Insurance_2306245466_be.restdto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyDTO {
    private String propertyID;
    private String propertyName;
    private UUID ownerID;
}