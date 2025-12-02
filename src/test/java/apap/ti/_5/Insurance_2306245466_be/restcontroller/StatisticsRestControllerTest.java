package apap.ti._5.Insurance_2306245466_be.restcontroller;

import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.DashboardStatisticsDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.DataPointDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.StatisticsResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.StatisticsRestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class StatisticsRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StatisticsRestService statisticsRestService;

    private StatisticsResponseDTO statisticsResponseDTO;
    private DashboardStatisticsDTO dashboardStatisticsDTO;

    @BeforeEach
    void setUp() {
        // Setup Data Points (untuk Chart)
        List<DataPointDTO> dataPoints = new ArrayList<>();
        dataPoints.add(new DataPointDTO("Jan", 10));
        dataPoints.add(new DataPointDTO("Feb", 15));

        statisticsResponseDTO = new StatisticsResponseDTO(dataPoints);

        // Setup Dashboard Stats (untuk Global Info)
        dashboardStatisticsDTO = DashboardStatisticsDTO.builder()
                .totalInsurancePlans(50L)
                .totalPolicies(120L)
                .totalClaims(30L)
                .build();
    }

    // ========================== GET STATISTICS (ORDERED PLAN) ==========================

    @Test
    void testGetStatistics_Success_DefaultParams() throws Exception {
        // Test tanpa param, harus pakai default value "3 Months" & "All Services"
        when(statisticsRestService.getOrderedPlanStatistics("3 Months", "All Services"))
                .thenReturn(statisticsResponseDTO);

        mockMvc.perform(get("/api/statistics"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data statistik berhasil dimuat."))
                .andExpect(jsonPath("$.data.dataPoints[0].label").value("Jan"))
                .andExpect(jsonPath("$.data.dataPoints[0].count").value(10));

        verify(statisticsRestService, times(1)).getOrderedPlanStatistics("3 Months", "All Services");
    }

    @Test
    void testGetStatistics_Success_CustomParams() throws Exception {
        // Test dengan param custom
        when(statisticsRestService.getOrderedPlanStatistics("12 Months", "Flight"))
                .thenReturn(statisticsResponseDTO);

        mockMvc.perform(get("/api/statistics")
                        .param("timePeriod", "12 Months")
                        .param("service", "Flight"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));

        verify(statisticsRestService, times(1)).getOrderedPlanStatistics("12 Months", "Flight");
    }

    @Test
    void testGetStatistics_Failure_Exception() throws Exception {
        // Simulasi error di service (misal parsing date gagal)
        when(statisticsRestService.getOrderedPlanStatistics(anyString(), anyString()))
                .thenThrow(new RuntimeException("Parsing error"));

        mockMvc.perform(get("/api/statistics"))
                .andDo(print())
                .andExpect(status().isBadRequest()) // Controller return 400
                .andExpect(jsonPath("$.message").value("Gagal memuat data statistik: Parsing error"));
    }

    // ========================== GET GLOBAL STATISTICS ==========================

    @Test
    void testGetGlobalStatistics_Success() throws Exception {
        when(statisticsRestService.getGlobalStats())
                .thenReturn(dashboardStatisticsDTO);

        mockMvc.perform(get("/api/statistics/global"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Global statistics retrieved successfully."))
                .andExpect(jsonPath("$.data.totalInsurancePlans").value(50))
                .andExpect(jsonPath("$.data.totalPolicies").value(120));

        verify(statisticsRestService, times(1)).getGlobalStats();
    }

    @Test
    void testGetGlobalStatistics_Failure() throws Exception {
        // Simulasi error DB connection dll
        when(statisticsRestService.getGlobalStats())
                .thenThrow(new RuntimeException("Database timeout"));

        mockMvc.perform(get("/api/statistics/global"))
                .andDo(print())
                .andExpect(status().isInternalServerError()) // Controller return 500
                .andExpect(jsonPath("$.message").value("Failed to retrieve statistics: Database timeout"));
    }

    // ========================== GET SERVICE DISTRIBUTION ==========================

    @Test
    void testGetServiceDistribution_Success() throws Exception {
        // Reuse statisticsResponseDTO karena strukturnya sama (List DataPoint)
        when(statisticsRestService.countTotalOrderedPlansByService())
                .thenReturn(statisticsResponseDTO);

        mockMvc.perform(get("/api/statistics/service-distribution"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Service distribution statistics retrieved successfully."))
                .andExpect(jsonPath("$.data.dataPoints[0].label").value("Jan")); // Label bisa berupa nama service

        verify(statisticsRestService, times(1)).countTotalOrderedPlansByService();
    }

    @Test
    void testGetServiceDistribution_Failure() throws Exception {
        when(statisticsRestService.countTotalOrderedPlansByService())
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/statistics/service-distribution"))
                .andDo(print())
                .andExpect(status().isInternalServerError()) // Controller return 500
                .andExpect(jsonPath("$.message").value("Failed to retrieve statistics: Unexpected error"));
    }
}