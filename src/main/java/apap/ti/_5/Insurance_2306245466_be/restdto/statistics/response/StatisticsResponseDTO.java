package apap.ti._5.Insurance_2306245466_be.restdto.statistics.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatisticsResponseDTO {
    private List<DataPointDTO> dataPoints;
}