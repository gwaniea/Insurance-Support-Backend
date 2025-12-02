package apap.ti._5.Insurance_2306245466_be.restservice;

import apap.ti._5.Insurance_2306245466_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306245466_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306245466_be.model.Policy;
import apap.ti._5.Insurance_2306245466_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306245466_be.repository.InsurancePlanRepository;
import apap.ti._5.Insurance_2306245466_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306245466_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306245466_be.restdto.bill.response.BillResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.policy.request.CreatePolicyDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.policy.response.PolicyResponseDTO;
import apap.ti._5.Insurance_2306245466_be.security.jwt.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PolicyRestServiceTest {

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private InsurancePlanRepository insurancePlanRepository;

    @Mock
    private OrderedPlanRepository orderedPlanRepository;

    @Mock
    private OrderedPlanRestService orderedPlanRestService;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private HttpServletRequest request;

    @Mock
    private ExternalApiService externalApiService;

    @InjectMocks
    private PolicyRestServiceImpl policyRestService;

    private Policy policy;
    private InsurancePlan insurancePlan;
    private OrderedPlan orderedPlan;
    private CreatePolicyDTO createPolicyDTO;
    private BillResponseDTO billResponseDTO;

    @BeforeEach
    void setUp() {
        // Setup Insurance Plan
        List<ServiceEnum> services = new ArrayList<>();
        services.add(ServiceEnum.Flight);

        insurancePlan = InsurancePlan.builder()
                .id("INS-1")
                .planName("Safe Flight")
                .price(500000)
                .coverage(10000000)
                .applicableService(services)
                .expiredByDays(30)
                .build();

        // Setup Policy
        policy = Policy.builder()
                .id("POL1") // ID format tanpa dash sesuai logic ID generator "POL" + num
                .bookingId("BOOK-123")
                .userId("USER-1")
                .status("Created")
                .service(ServiceEnum.Flight)
                .totalPrice(500000)
                .totalCoverage(10000000)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .orderedPlans(new ArrayList<>()) // Init empty list to avoid NPE in DTO conversion
                .build();

        // Setup Ordered Plan
        orderedPlan = OrderedPlan.builder()
                .id("POL1-OP1")
                .policy(policy)
                .insurancePlan(insurancePlan)
                .status("Ordered")
                .expiredDate(LocalDate.now().plusDays(30))
                .claims(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Link OrderedPlan back to Policy for DTO conversion consistency
        policy.setOrderedPlans(Arrays.asList(orderedPlan));

        // Setup DTOs
        createPolicyDTO = new CreatePolicyDTO();
        createPolicyDTO.setBookingId("BOOK-123");
        createPolicyDTO.setService(ServiceEnum.Flight);
        createPolicyDTO.setInsurancePlanId(Arrays.asList("INS-1"));

        billResponseDTO = BillResponseDTO.builder()
                .billId("BILL-1")
                .status("UNPAID")
                .build();
    }

    // ========================== GET ALL POLICY ==========================

    @Test
    void testGetAllPolicy_Superadmin() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        List<Policy> policies = Arrays.asList(policy);
        when(policyRepository.findBySearchKeyword(anyString(), any(Sort.class))).thenReturn(policies);
        when(orderedPlanRestService.checkIfAllRejectedAndExpired(anyString())).thenReturn(false);

        List<PolicyResponseDTO> result = policyRestService.getAllPolicy("test");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("POL1", result.get(0).getId());
    }

    @Test
    void testGetAllPolicy_Customer() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        List<Policy> policies = Arrays.asList(policy);
        when(policyRepository.findBySearchKeywordAndUserId(any(Sort.class), eq("USER-1"), anyString()))
                .thenReturn(policies);
        when(orderedPlanRestService.checkIfAllRejectedAndExpired(anyString())).thenReturn(false);

        List<PolicyResponseDTO> result = policyRestService.getAllPolicy("test");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllPolicy_Unauthorized() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider"); // Role not allowed

        assertThrows(SecurityException.class, () -> {
            policyRestService.getAllPolicy("test");
        });
    }

    // ========================== GET POLICY BY ID ==========================

    @Test
    void testGetPolicyById_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");

        when(policyRepository.findPolicyById("POL1")).thenReturn(policy);
        when(orderedPlanRestService.checkIfAllRejectedAndExpired("POL1")).thenReturn(false);

        PolicyResponseDTO result = policyRestService.getPolicyById("POL1");

        assertNotNull(result);
        assertEquals("POL1", result.getId());
    }

    @Test
    void testGetPolicyById_NotFound() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");

        when(policyRepository.findPolicyById("POL-UNKNOWN")).thenReturn(null);

        PolicyResponseDTO result = policyRestService.getPolicyById("POL-UNKNOWN");

        assertNull(result);
    }

    @Test
    void testGetPolicyById_Unauthorized() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider");

        assertThrows(SecurityException.class, () -> {
            policyRestService.getPolicyById("POL1");
        });
    }

    // ========================== CREATE POLICY ==========================

    @Test
    void testCreatePolicy_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        // Mock External API Validation
        when(externalApiService.validateBookingId(anyString(), anyString())).thenReturn(true);

        // Mock ID Generation
        when(policyRepository.countAllByIdIsNotNull()).thenReturn(0);

        // Mock Plan Retrieval
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull("INS-1")).thenReturn(insurancePlan);
        when(orderedPlanRestService.createOrderedPlan(anyInt(), any(Policy.class), any(InsurancePlan.class)))
                .thenReturn(orderedPlan);

        // Mock Saves
        when(policyRepository.save(any(Policy.class))).thenReturn(policy);
        when(orderedPlanRepository.saveAll(anyList())).thenReturn(Arrays.asList(orderedPlan));

        // Mock Bill Creation
        when(externalApiService.createBill(anyString(), anyLong(), anyString(), anyString()))
                .thenReturn(billResponseDTO);

        PolicyResponseDTO result = policyRestService.createPolicy(createPolicyDTO);

        assertNotNull(result);
        assertEquals("POL1", result.getId());
        verify(policyRepository, times(2)).save(any(Policy.class)); // 1st save init, 2nd save with totals/plans
        verify(externalApiService, times(1)).createBill(anyString(), anyLong(), anyString(), anyString());
    }

    @Test
    void testCreatePolicy_InvalidBooking() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(externalApiService.validateBookingId(anyString(), anyString())).thenReturn(false);

        PolicyResponseDTO result = policyRestService.createPolicy(createPolicyDTO);

        assertNull(result);
        verify(policyRepository, never()).save(any(Policy.class));
    }

    @Test
    void testCreatePolicy_PlanNotFound() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(externalApiService.validateBookingId(anyString(), anyString())).thenReturn(true);
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull("INS-1")).thenReturn(null);

        PolicyResponseDTO result = policyRestService.createPolicy(createPolicyDTO);

        assertNull(result);
    }

    @Test
    void testCreatePolicy_DuplicatePlanInRequest() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        // DTO with duplicate plans
        createPolicyDTO.setInsurancePlanId(Arrays.asList("INS-1", "INS-1"));

        when(externalApiService.validateBookingId(anyString(), anyString())).thenReturn(true);
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull("INS-1")).thenReturn(insurancePlan);

        // Setup ordered plan creation for the first iteration to prevent NPE before second iteration fails
        when(orderedPlanRestService.createOrderedPlan(anyInt(), any(Policy.class), any(InsurancePlan.class)))
                .thenReturn(orderedPlan);

        PolicyResponseDTO result = policyRestService.createPolicy(createPolicyDTO);

        // Expect null because duplications check: if (insurancePlans.contains(plan)) return null;
        assertNull(result);
    }

    @Test
    void testCreatePolicy_ServiceMismatch() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        // Plan with only Accommodation service
        List<ServiceEnum> accomService = new ArrayList<>();
        accomService.add(ServiceEnum.Accommodation);
        InsurancePlan invalidServicePlan = insurancePlan.toBuilder()
                .applicableService(accomService)
                .build();

        // DTO requests Flight service
        createPolicyDTO.setService(ServiceEnum.Flight);

        when(externalApiService.validateBookingId(anyString(), anyString())).thenReturn(true);
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull("INS-1")).thenReturn(invalidServicePlan);

        PolicyResponseDTO result = policyRestService.createPolicy(createPolicyDTO);

        assertNull(result);
    }

    @Test
    void testCreatePolicy_BillCreationFail_Handled() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(externalApiService.validateBookingId(anyString(), anyString())).thenReturn(true);
        when(insurancePlanRepository.findByIdAndDeletedAtIsNull("INS-1")).thenReturn(insurancePlan);
        when(orderedPlanRestService.createOrderedPlan(anyInt(), any(Policy.class), any(InsurancePlan.class)))
                .thenReturn(orderedPlan);
        when(policyRepository.save(any(Policy.class))).thenReturn(policy);
        when(orderedPlanRepository.saveAll(anyList())).thenReturn(Arrays.asList(orderedPlan));

        // Mock Bill Creation throwing Exception
        when(externalApiService.createBill(anyString(), anyLong(), anyString(), anyString()))
                .thenThrow(new RuntimeException("API Error"));

        PolicyResponseDTO result = policyRestService.createPolicy(createPolicyDTO);

        // Should still return policy, bill failure is logged to syserr but doesn't stop flow in implementation
        assertNotNull(result);
        assertEquals("POL1", result.getId());
    }

    @Test
    void testCreatePolicy_Unauthorized() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider");

        assertThrows(SecurityException.class, () -> {
            policyRestService.createPolicy(createPolicyDTO);
        });
    }

    // ========================== UPDATE POLICY STATUS (CALLBACK) ==========================

    @Test
    void testUpdatePolicyStatusFromCallback_Success_Paid() {
        when(policyRepository.findPolicyById("POL1")).thenReturn(policy);
        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL1"), any(Sort.class)))
                .thenReturn(Arrays.asList(orderedPlan));

        when(policyRepository.save(any(Policy.class))).thenReturn(policy); // Save policy status

        Boolean result = policyRestService.updatePolicyStatusFromCallback("BILL-1", "PAID", "POL1");

        assertTrue(result);
        verify(policyRepository, times(1)).save(argThat(p -> p.getStatus().equals("Paid")));
        verify(orderedPlanRepository, times(1)).saveAll(anyList());
    }

    @Test
    void testUpdatePolicyStatusFromCallback_Failed() {
        when(policyRepository.findPolicyById("POL1")).thenReturn(policy);

        Boolean result = policyRestService.updatePolicyStatusFromCallback("BILL-1", "FAILED", "POL1");

        assertFalse(result);
        verify(policyRepository, never()).save(any(Policy.class));
    }

    @Test
    void testUpdatePolicyStatusFromCallback_PolicyNotFound() {
        when(policyRepository.findPolicyById("POL-UNKNOWN")).thenReturn(null);

        Boolean result = policyRestService.updatePolicyStatusFromCallback("BILL-1", "PAID", "POL-UNKNOWN");

        assertFalse(result);
    }

    @Test
    void testUpdatePolicyStatusFromCallback_AlreadyPaid() {
        Policy paidPolicy = policy.toBuilder().status("Paid").build();
        when(policyRepository.findPolicyById("POL1")).thenReturn(paidPolicy);

        Boolean result = policyRestService.updatePolicyStatusFromCallback("BILL-1", "PAID", "POL1");

        assertFalse(result);
    }

    @Test
    void testUpdatePolicyStatusFromCallback_Expired() {
        Policy expiredPolicy = policy.toBuilder().status("Expired").build();
        when(policyRepository.findPolicyById("POL1")).thenReturn(expiredPolicy);

        Boolean result = policyRestService.updatePolicyStatusFromCallback("BILL-1", "PAID", "POL1");

        assertFalse(result);
    }

    @Test
    void testUpdatePolicyStatusFromCallback_UnknownStatus() {
        when(policyRepository.findPolicyById("POL1")).thenReturn(policy);

        Boolean result = policyRestService.updatePolicyStatusFromCallback("BILL-1", "UNKNOWN", "POL1");

        assertFalse(result);
    }

    @Test
    void testCheckAuthorization_MissingToken() {
        when(request.getHeader("Authorization")).thenReturn(null);

        assertThrows(SecurityException.class, () -> {
            policyRestService.getPolicyById("POL1");
        });
    }
}