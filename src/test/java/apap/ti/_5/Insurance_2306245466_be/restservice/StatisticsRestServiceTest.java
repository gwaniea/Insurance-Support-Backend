package apap.ti._5.Insurance_2306245466_be.restservice;

import apap.ti._5.Insurance_2306245466_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306245466_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306245466_be.repository.ClaimRepository;
import apap.ti._5.Insurance_2306245466_be.repository.InsurancePlanRepository;
import apap.ti._5.Insurance_2306245466_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306245466_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.DashboardStatisticsDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.StatisticsResponseDTO;
import apap.ti._5.Insurance_2306245466_be.security.jwt.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StatisticsRestServiceTest {

    @Mock
    private OrderedPlanRepository orderedPlanRepository;

    @Mock
    private InsurancePlanRepository insurancePlanRepository;

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private StatisticsRestServiceImpl statisticsRestService;

    private OrderedPlan orderedPlan;

    @BeforeEach
    void setUp() {
        orderedPlan = OrderedPlan.builder()
                .id("OP-1")
                .createdAt(LocalDateTime.now())
                .status("Active")
                .build();
    }

    // ========================== GET ORDERED PLAN STATISTICS ==========================

    @Test
    void testGetOrderedPlanStatistics_Success_Superadmin_DefaultParams() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        // Mock repository returning data
        when(orderedPlanRepository.findByCreatedAtAfterAndService(any(LocalDateTime.class), isNull()))
                .thenReturn(Arrays.asList(orderedPlan));

        StatisticsResponseDTO result = statisticsRestService.getOrderedPlanStatistics(null, null);

        assertNotNull(result);
        assertNotNull(result.getDataPoints());
        assertFalse(result.getDataPoints().isEmpty());
        // Verify RBAC logic: Superadmin calls generic method without providerId
        verify(orderedPlanRepository, times(1)).findByCreatedAtAfterAndService(any(LocalDateTime.class), isNull());
    }

    @Test
    void testGetOrderedPlanStatistics_Success_InsuranceProvider_SpecificParams() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("PROV-1");

        // Param "6 Months", "Flight"
        when(orderedPlanRepository.findByCreatedAtAfterAndServiceAndProviderId(any(LocalDateTime.class), eq(ServiceEnum.Flight), eq("PROV-1")))
                .thenReturn(Arrays.asList(orderedPlan));

        StatisticsResponseDTO result = statisticsRestService.getOrderedPlanStatistics("6 Months", "Flight");

        assertNotNull(result);
        // Verify RBAC logic: Provider calls specific method with providerId
        verify(orderedPlanRepository, times(1)).findByCreatedAtAfterAndServiceAndProviderId(any(LocalDateTime.class), eq(ServiceEnum.Flight), eq("PROV-1"));
    }

    @Test
    void testGetOrderedPlanStatistics_TimePeriodLogic_12Months() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        when(orderedPlanRepository.findByCreatedAtAfterAndService(any(LocalDateTime.class), isNull()))
                .thenReturn(Collections.emptyList());

        statisticsRestService.getOrderedPlanStatistics("12 Months", "All Services");

        // Verify date calculation logic implicitly via argument captor or simple verify
        // Here we just verify the call happened
        verify(orderedPlanRepository, times(1)).findByCreatedAtAfterAndService(any(LocalDateTime.class), isNull());
    }

    @Test
    void testGetOrderedPlanStatistics_ServiceEnumConversion() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        when(orderedPlanRepository.findByCreatedAtAfterAndService(any(LocalDateTime.class), eq(ServiceEnum.Accommodation)))
                .thenReturn(Collections.emptyList());

        statisticsRestService.getOrderedPlanStatistics("3 Months", "Accommodation");

        verify(orderedPlanRepository, times(1)).findByCreatedAtAfterAndService(any(LocalDateTime.class), eq(ServiceEnum.Accommodation));
    }

    @Test
    void testGetOrderedPlanStatistics_ServiceEnumConversion_TourPackage() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        when(orderedPlanRepository.findByCreatedAtAfterAndService(any(LocalDateTime.class), eq(ServiceEnum.Package)))
                .thenReturn(Collections.emptyList());

        statisticsRestService.getOrderedPlanStatistics("3 Months", "Tour Package");

        verify(orderedPlanRepository, times(1)).findByCreatedAtAfterAndService(any(LocalDateTime.class), eq(ServiceEnum.Package));
    }

    @Test
    void testGetOrderedPlanStatistics_ServiceEnumConversion_Rental() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        when(orderedPlanRepository.findByCreatedAtAfterAndService(any(LocalDateTime.class), eq(ServiceEnum.Rentals)))
                .thenReturn(Collections.emptyList());

        statisticsRestService.getOrderedPlanStatistics("3 Months", "Rental");

        verify(orderedPlanRepository, times(1)).findByCreatedAtAfterAndService(any(LocalDateTime.class), eq(ServiceEnum.Rentals));
    }

    @Test
    void testGetOrderedPlanStatistics_Unauthorized_Customer() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");

        assertThrows(SecurityException.class, () -> {
            statisticsRestService.getOrderedPlanStatistics("3 Months", "All Services");
        });
    }

    @Test
    void testGetOrderedPlanStatistics_MissingToken() {
        when(request.getHeader("Authorization")).thenReturn(null);

        assertThrows(SecurityException.class, () -> {
            statisticsRestService.getOrderedPlanStatistics(null, null);
        });
    }

    // ========================== GET GLOBAL STATS ==========================

    @Test
    void testGetGlobalStats_Success() {
        when(insurancePlanRepository.countAllByDeletedAtIsNull()).thenReturn(50);
        when(policyRepository.count()).thenReturn(100L);
        when(claimRepository.count()).thenReturn(20L);

        DashboardStatisticsDTO result = statisticsRestService.getGlobalStats();

        assertNotNull(result);
        assertEquals(50, result.getTotalInsurancePlans());
        assertEquals(100, result.getTotalPolicies());
        assertEquals(20, result.getTotalClaims());
    }

    // ========================== COUNT TOTAL ORDERED PLANS BY SERVICE ==========================

    @Test
    void testCountTotalOrderedPlansByService_Success_Superadmin() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        // Mock result: List of Object[] where [0] is ServiceName (String), [1] is Count (Long)
        List<Object[]> mockResults = new ArrayList<>();
        mockResults.add(new Object[]{"Flight", 10L});
        mockResults.add(new Object[]{"Accommodation", 5L});

        when(orderedPlanRepository.countTotalOrderedPlansByService()).thenReturn(mockResults);

        StatisticsResponseDTO result = statisticsRestService.countTotalOrderedPlansByService();

        assertNotNull(result);
        assertEquals(2, result.getDataPoints().size());
        assertEquals("Flight", result.getDataPoints().get(0).getLabel());
        assertEquals(10, result.getDataPoints().get(0).getCount());
    }

    @Test
    void testCountTotalOrderedPlansByService_Success_InsuranceProvider() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("PROV-1");

        List<Object[]> mockResults = new ArrayList<>();
        mockResults.add(new Object[]{"Flight", 3L});

        when(orderedPlanRepository.countTotalOrderedPlansByServiceAndProviderId("PROV-1")).thenReturn(mockResults);

        StatisticsResponseDTO result = statisticsRestService.countTotalOrderedPlansByService();

        assertNotNull(result);
        assertEquals(1, result.getDataPoints().size());
        assertEquals(3, result.getDataPoints().get(0).getCount());
    }

    @Test
    void testCountTotalOrderedPlansByService_Unauthorized() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");

        assertThrows(SecurityException.class, () -> {
            statisticsRestService.countTotalOrderedPlansByService();
        });
    }

    @Test
    void testCheckAuthorization_Helper_InvalidToken() {
        // This tests the helper method behavior when token doesn't start with Bearer
        when(request.getHeader("Authorization")).thenReturn("InvalidToken");

        assertThrows(SecurityException.class, () -> {
            statisticsRestService.getOrderedPlanStatistics(null, null);
        });
    }
}