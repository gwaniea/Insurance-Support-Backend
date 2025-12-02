package apap.ti._5.Insurance_2306245466_be.restservice;

import apap.ti._5.Insurance_2306245466_be.model.Claim;
import apap.ti._5.Insurance_2306245466_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306245466_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306245466_be.model.Policy;
import apap.ti._5.Insurance_2306245466_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306245466_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306245466_be.restdto.orderedplan.response.OrderedPlanResponseDTO;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderedPlanRestServiceTest {

    @Mock
    private OrderedPlanRepository orderedPlanRepository;

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private OrderedPlanRestServiceImpl orderedPlanRestService;

    private OrderedPlan orderedPlan;
    private Policy policy;
    private InsurancePlan insurancePlan;
    private Claim claim;

    @BeforeEach
    void setUp() {
        // Setup Claim
        claim = Claim.builder()
                .id("CLAIM-1")
                .build();
        List<Claim> claims = new ArrayList<>();
        claims.add(claim);

        // Setup Insurance Plan
        insurancePlan = InsurancePlan.builder()
                .id("INS-1")
                .planName("Safe Flight")
                .expiredByDays(30)
                .build();

        // Setup Policy
        policy = Policy.builder()
                .id("POL-1")
                .status("Active")
                .build();

        // Setup Ordered Plan
        orderedPlan = OrderedPlan.builder()
                .id("OP-1")
                .status("Active")
                .expiredDate(LocalDate.now().plusDays(30)) // Active by default
                .insurancePlan(insurancePlan)
                .policy(policy)
                .claims(claims)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // ========================== GET BY INSURANCE PLAN ID ==========================

    @Test
    void testGetOrderedPlansByInsurancePlanId_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider");

        when(orderedPlanRepository.findOrderedPlanByInsurancePlanId("INS-1"))
                .thenReturn(Arrays.asList(orderedPlan));

        // Mock recursive check logic (simulating empty list to avoid logic inside check)
        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), isNull()))
                .thenReturn(Collections.emptyList());

        List<OrderedPlanResponseDTO> result = orderedPlanRestService.getOrderedPlansByInsurancePlanId("INS-1");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("OP-1", result.get(0).getId());
        assertEquals("INS-1", result.get(0).getInsurancePlanId());
    }

    @Test
    void testGetOrderedPlansByInsurancePlanId_Unauthorized() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("RandomRole");

        assertThrows(SecurityException.class, () -> {
            orderedPlanRestService.getOrderedPlansByInsurancePlanId("INS-1");
        });
    }

    // ========================== GET BY POLICY ID ==========================

    @Test
    void testGetOrderedPlansByPolicyId_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");

        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), any(Sort.class)))
                .thenReturn(Arrays.asList(orderedPlan));

        // Mock check expiry logic
        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), isNull()))
                .thenReturn(Collections.emptyList());

        List<OrderedPlanResponseDTO> result = orderedPlanRestService.getOrderedPlansByPolicyId("POL-1");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("POL-1", result.get(0).getPolicyId());
    }

    @Test
    void testGetOrderedPlansByPolicyId_Unauthorized() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("RandomRole");

        assertThrows(SecurityException.class, () -> {
            orderedPlanRestService.getOrderedPlansByPolicyId("POL-1");
        });
    }

    // ========================== GET BY ID ==========================

    @Test
    void testGetOrderedPlanById_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        when(orderedPlanRepository.findById("OP-1")).thenReturn(Optional.of(orderedPlan));

        // Mock check expiry logic
        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), isNull()))
                .thenReturn(Collections.emptyList());

        OrderedPlanResponseDTO result = orderedPlanRestService.getOrderedPlanById("OP-1");

        assertNotNull(result);
        assertEquals("OP-1", result.getId());
    }

    @Test
    void testGetOrderedPlanById_NotFound() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        when(orderedPlanRepository.findById("OP-UNKNOWN")).thenReturn(Optional.empty());

        OrderedPlanResponseDTO result = orderedPlanRestService.getOrderedPlanById("OP-UNKNOWN");

        assertNull(result);
    }

    @Test
    void testGetOrderedPlanById_Unauthorized() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider"); // Authorized roles: SA, Cust

        // Note: Implementation only allows Superadmin & Customer, InsuranceProvider is not in the IF check in Code provided
        assertThrows(SecurityException.class, () -> {
            orderedPlanRestService.getOrderedPlanById("OP-1");
        });
    }

    // ========================== LOGIC CHECKS (ACCEPTED/REJECTED) ==========================

    @Test
    void testCheckIfAllAccepted_True() {
        OrderedPlan op1 = orderedPlan.toBuilder().status("Paid").build();
        OrderedPlan op2 = orderedPlan.toBuilder().status("Claimed").build();

        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), isNull()))
                .thenReturn(Arrays.asList(op1, op2));

        Boolean result = orderedPlanRestService.checkIfAllAccepted("POL-1");
        assertTrue(result);
    }

    @Test
    void testCheckIfAllAccepted_False_Rejected() {
        OrderedPlan op1 = orderedPlan.toBuilder().status("Rejected").build();

        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), isNull()))
                .thenReturn(Arrays.asList(op1));

        Boolean result = orderedPlanRestService.checkIfAllAccepted("POL-1");
        assertFalse(result);
    }

    @Test
    void testCheckIfAllAccepted_False_Waiting() {
        OrderedPlan op1 = orderedPlan.toBuilder().status("Waiting for Review").build();

        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), isNull()))
                .thenReturn(Arrays.asList(op1));

        Boolean result = orderedPlanRestService.checkIfAllAccepted("POL-1");
        assertFalse(result);
    }

    @Test
    void testCheckIfAnyAccepted_True() {
        OrderedPlan op1 = orderedPlan.toBuilder().status("Claimed").build();

        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), isNull()))
                .thenReturn(Arrays.asList(op1));

        Boolean result = orderedPlanRestService.checkIfAnyAccepted("POL-1");
        assertTrue(result);
    }

    @Test
    void testCheckIfAnyAccepted_False() {
        OrderedPlan op1 = orderedPlan.toBuilder().status("Paid").build();

        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), isNull()))
                .thenReturn(Arrays.asList(op1));

        Boolean result = orderedPlanRestService.checkIfAnyAccepted("POL-1");
        assertFalse(result);
    }

    // ========================== CHECK IF ALL REJECTED AND EXPIRED (COMPLEX) ==========================

    @Test
    void testCheckIfAllRejectedAndExpired_EmptyList() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), isNull()))
                .thenReturn(Collections.emptyList());

        Boolean result = orderedPlanRestService.checkIfAllRejectedAndExpired("POL-1");
        assertFalse(result);
    }

    @Test
    void testCheckIfAllRejectedAndExpired_UpdateToExpired_ReturnsTrue() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        // Plan is NOT Claimed AND Date IS Before Now -> Expired
        OrderedPlan expiredOp = orderedPlan.toBuilder()
                .status("Active")
                .expiredDate(LocalDate.now().minusDays(1))
                .build();

        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), isNull()))
                .thenReturn(Arrays.asList(expiredOp));
        when(policyRepository.findPolicyById("POL-1")).thenReturn(policy);

        Boolean result = orderedPlanRestService.checkIfAllRejectedAndExpired("POL-1");

        assertTrue(result); // Result is true because all plans loop entered the 'if' block (update to expired)
        verify(orderedPlanRepository, times(1)).save(any(OrderedPlan.class)); // Verify OP updated
        verify(policyRepository, times(1)).save(any(Policy.class)); // Verify Policy updated to Expired
    }

    @Test
    void testCheckIfAllRejectedAndExpired_ActivePlan_ReturnsFalse() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        // Plan is Active and Date is Future -> else block -> result = false
        OrderedPlan activeOp = orderedPlan.toBuilder()
                .status("Active")
                .expiredDate(LocalDate.now().plusDays(10))
                .build();

        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), isNull()))
                .thenReturn(Arrays.asList(activeOp));

        Boolean result = orderedPlanRestService.checkIfAllRejectedAndExpired("POL-1");

        assertFalse(result);
        verify(orderedPlanRepository, never()).save(any(OrderedPlan.class)); // No update
    }

    @Test
    void testCheckIfAllRejectedAndExpired_ClaimedPlan_ReturnsFalse() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        // Plan is Claimed (even if expired date is past) -> else block -> result = false
        OrderedPlan claimedOp = orderedPlan.toBuilder()
                .status("Claimed")
                .expiredDate(LocalDate.now().minusDays(10))
                .build();

        when(orderedPlanRepository.findOrderedPlanByPolicyId(eq("POL-1"), isNull()))
                .thenReturn(Arrays.asList(claimedOp));

        Boolean result = orderedPlanRestService.checkIfAllRejectedAndExpired("POL-1");

        assertFalse(result);
    }

    // ========================== CREATE ORDERED PLAN ==========================

    @Test
    void testCreateOrderedPlan_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");

        Integer index = 0;
        OrderedPlan result = orderedPlanRestService.createOrderedPlan(index, policy, insurancePlan);

        assertNotNull(result);
        assertEquals("POL-1-OP1", result.getId());
        assertEquals("Ordered", result.getStatus());
        assertEquals(policy, result.getPolicy());
        assertEquals(insurancePlan, result.getInsurancePlan());
    }

    @Test
    void testCreateOrderedPlan_Unauthorized() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider"); // Only SA & Cust allowed

        assertThrows(SecurityException.class, () -> {
            orderedPlanRestService.createOrderedPlan(0, policy, insurancePlan);
        });
    }

    @Test
    void testCheckAuthorization_MissingToken() {
        when(request.getHeader("Authorization")).thenReturn(null);

        assertThrows(SecurityException.class, () -> {
            orderedPlanRestService.getOrderedPlanById("OP-1");
        });
    }
}