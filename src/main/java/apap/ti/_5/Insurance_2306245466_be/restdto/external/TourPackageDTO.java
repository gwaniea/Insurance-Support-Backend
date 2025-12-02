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
public class TourPackageDTO {

    private String id;
    private String userId;
    private String packageName;
    private Integer quota;
    private Long price;
    private String status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;

}
