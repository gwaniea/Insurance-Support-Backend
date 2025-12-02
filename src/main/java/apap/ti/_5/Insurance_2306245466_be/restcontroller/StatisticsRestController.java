package apap.ti._5.Insurance_2306245466_be.restcontroller;

import apap.ti._5.Insurance_2306245466_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.DashboardStatisticsDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.StatisticsResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.StatisticsRestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsRestController {

    @Autowired
    private StatisticsRestService statisticsRestService;

    // Mengambil data statistik ordered plan berdasarkan periode waktu tertentu dan jenis layanan.
    @GetMapping("")
    public ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> getStatistics(
            @RequestParam(required = false, defaultValue = "3 Months") String timePeriod,
            @RequestParam(required = false, defaultValue = "All Services") String service
    ) {
        var baseResponseDTO = new BaseResponseDTO<StatisticsResponseDTO>();
        try {
            StatisticsResponseDTO data = statisticsRestService.getOrderedPlanStatistics(timePeriod, service);
            baseResponseDTO.setData(data);
            baseResponseDTO.setMessage("Data statistik berhasil dimuat.");
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            baseResponseDTO.setMessage("Gagal memuat data statistik: " + e.getMessage());
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
    }

    // Mengambil ringkasan statistik global yang mencakup total rencana, total polis, dan total klaim.
    @GetMapping("/global")
    public ResponseEntity<BaseResponseDTO<DashboardStatisticsDTO>> getGlobalStatistics() {
        var baseResponseDTO = new BaseResponseDTO<DashboardStatisticsDTO>();
        try {
            DashboardStatisticsDTO data = statisticsRestService.getGlobalStats();
            baseResponseDTO.setData(data);
            baseResponseDTO.setMessage("Global statistics retrieved successfully.");
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            baseResponseDTO.setMessage("Failed to retrieve statistics: " + e.getMessage());
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Mengambil data distribusi jumlah ordered plan yang dikelompokkan berdasarkan jenis layanan (Service Enum).
    @GetMapping("/service-distribution")
    public ResponseEntity<BaseResponseDTO<StatisticsResponseDTO>> getServiceDistribution() {
        var baseResponseDTO = new BaseResponseDTO<StatisticsResponseDTO>();
        try {
            StatisticsResponseDTO data = statisticsRestService.countTotalOrderedPlansByService();
            baseResponseDTO.setData(data);
            baseResponseDTO.setMessage("Service distribution statistics retrieved successfully.");
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            baseResponseDTO.setMessage("Failed to retrieve statistics: " + e.getMessage());
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
