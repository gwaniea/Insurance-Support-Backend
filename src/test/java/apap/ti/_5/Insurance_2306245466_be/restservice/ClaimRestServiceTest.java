package apap.ti._5.Insurance_2306245466_be.restservice;

import apap.ti._5.Insurance_2306245466_be.model.Claim;
import apap.ti._5.Insurance_2306245466_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306245466_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306245466_be.model.Policy;
import apap.ti._5.Insurance_2306245466_be.repository.ClaimRepository;
import apap.ti._5.Insurance_2306245466_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306245466_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.ClaimAcceptDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.ClaimRejectDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.CreateClaimDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.response.ClaimResponseDTO;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClaimRestServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private OrderedPlanRepository orderedPlanRepository;

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private PolicyRestService policyRestService;

    @Mock
    private OrderedPlanRestService orderedPlanRestService;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private ClaimRestServiceImpl claimRestService;

    private Claim claim;
    private OrderedPlan orderedPlan;
    private Policy policy;
    private InsurancePlan insurancePlan;
    private CreateClaimDTO createClaimDTO;
    private ClaimAcceptDTO claimAcceptDTO;
    private ClaimRejectDTO claimRejectDTO;

    @BeforeEach
    void setUp() {
        // Setup Insurance Plan
        insurancePlan = InsurancePlan.builder()
                .id("IP-1")
                .planName("Health Plan A")
                .build();

        // Setup Policy
        // PERBAIKAN: Mengubah ID dari "POL-1" menjadi "POL1" agar parsing logic (substring ke index "-") bekerja benar
        policy = Policy.builder()
                .id("POL1")
                .status("Active")
                .userId("user123")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Setup Ordered Plan
        // PERBAIKAN: ID mengikuti format POL1-OP1
        orderedPlan = OrderedPlan.builder()
                .id("POL1-OP1")
                .status("Paid")
                .policy(policy)
                .insurancePlan(insurancePlan)
                .expiredDate(LocalDate.now().plusMonths(6))
                .build();

        // Setup Claim
        // PERBAIKAN: ID mengikuti format POL1-OP1-CLAIM1
        claim = Claim.builder()
                .id("POL1-OP1-CLAIM1")
                .status("Waiting for Review")
                .proof("http://proof.com/img.jpg")
                .orderedPlan(orderedPlan)
                .createdAt(LocalDateTime.now().minusDays(2))
                .updatedAt(LocalDateTime.now())
                .build();

        // Setup DTOs
        createClaimDTO = new CreateClaimDTO();
        createClaimDTO.setOrderedPlanId("POL1-OP1");
        createClaimDTO.setProof("http://proof.com/img.jpg");

        claimAcceptDTO = new ClaimAcceptDTO();
        claimAcceptDTO.setId("POL1-OP1-CLAIM1");
        claimAcceptDTO.setAcceptedNote("Dokumen Valid");

        claimRejectDTO = new ClaimRejectDTO();
        claimRejectDTO.setId("POL1-OP1-CLAIM1");
        claimRejectDTO.setRejectionReason("Dokumen Kurang");
        claimRejectDTO.setRejectionDescription("Mohon upload KTP");
    }

    // ========================== GET ALL CLAIMS ==========================

    @Test
    void testGetAllClaims_Success_Superadmin() {
        // Mock authorization
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        // Mock repository
        List<Claim> claims = Arrays.asList(claim);
        when(claimRepository.findBySearchKeyword(anyString(), anyString(), isNull(), any(Sort.class)))
                .thenReturn(claims);
        when(orderedPlanRestService.checkIfAllRejectedAndExpired(anyString())).thenReturn(false);

        // Execute
        List<ClaimResponseDTO> result = claimRestService.getAllClaims("test", "Waiting", null);

        // Verify
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("POL1-OP1-CLAIM1", result.get(0).getId());
        assertEquals("Waiting for Review", result.get(0).getStatus());
        verify(claimRepository, times(1)).findBySearchKeyword(anyString(), anyString(), isNull(), any(Sort.class));
    }

    @Test
    void testGetAllClaims_Success_InsuranceProvider() {
        // Mock authorization
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider");

        List<Claim> claims = Arrays.asList(claim);
        when(claimRepository.findBySearchKeyword(isNull(), isNull(), isNull(), any(Sort.class)))
                .thenReturn(claims);
        when(orderedPlanRestService.checkIfAllRejectedAndExpired(anyString())).thenReturn(false);

        List<ClaimResponseDTO> result = claimRestService.getAllClaims(null, null, null);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllClaims_Unauthorized() {
        // Mock authorization as Customer (not allowed)
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");

        // Execute & Verify
        assertThrows(SecurityException.class, () -> {
            claimRestService.getAllClaims(null, null, null);
        });
    }

    @Test
    void testGetAllClaims_EmptyResult() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(claimRepository.findBySearchKeyword(anyString(), anyString(), isNull(), any(Sort.class)))
                .thenReturn(Collections.emptyList());

        List<ClaimResponseDTO> result = claimRestService.getAllClaims("nonexistent", "Waiting", null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========================== GET ALL CUST CLAIMS ==========================

    @Test
    void testGetAllCustClaims_Success() {
        // Mock authorization
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("user123");

        // Create proper mocks with matching IDs
        Sort sort = Sort.by("createdAt").ascending();

        // Mock Step 1: Get user's policies (must contain POL1)
        List<Policy> userPolicies = Arrays.asList(policy);
        when(policyRepository.findPolicyByUserId("user123", sort))
                .thenReturn(userPolicies);

        // Mock Step 2: Verify policy exists
        when(policyRepository.findPolicyById("POL1"))
                .thenReturn(policy);

        // Mock Step 3: Get ordered plans for policy (must contain POL1-OP1)
        List<OrderedPlan> policyOrderedPlans = Arrays.asList(orderedPlan);
        when(orderedPlanRepository.findOrderedPlanByPolicyId("POL1", sort))
                .thenReturn(policyOrderedPlans);

        // Mock Step 4: Get claims for ordered plan
        List<Claim> orderedPlanClaims = Arrays.asList(claim);
        when(claimRepository.findClaimByOrderedPlanId("POL1-OP1", sort))
                .thenReturn(orderedPlanClaims);

        // Mock Step 5: Check expiry
        when(orderedPlanRestService.checkIfAllRejectedAndExpired("POL1-OP1"))
                .thenReturn(false);

        // Execute
        List<ClaimResponseDTO> result = claimRestService.getAllCustClaims("POL1-OP1");

        // Verify
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("POL1-OP1-CLAIM1", result.get(0).getId());
        assertEquals("Waiting for Review", result.get(0).getStatus());
    }

    @Test
    void testGetAllCustClaims_PolicyNotFound() {
        // Mock authorization
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("user123");

        // Return empty list - user tidak punya policy POL999
        when(policyRepository.findPolicyByUserId("user123", Sort.by("createdAt").ascending()))
                .thenReturn(Collections.emptyList());

        // Expect SecurityException
        SecurityException exception = assertThrows(SecurityException.class, () -> {
            claimRestService.getAllCustClaims("POL999-OP1");
        });

        assertEquals("Forbidden: You are not authorized to perform this action", exception.getMessage());
    }

    @Test
    void testGetAllCustClaims_OrderedPlanNotFound() {
        // Setup
        Policy policyWithId = policy.toBuilder()
                .id("POL1")
                .userId("user123")
                .build();

        // Mock authorization
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("user123");

        // User punya policy POL1
        when(policyRepository.findPolicyByUserId("user123", Sort.by("createdAt").ascending()))
                .thenReturn(Arrays.asList(policyWithId));
        when(policyRepository.findPolicyById("POL1"))
                .thenReturn(policyWithId);

        // Tapi ordered plan POL1-OP999 tidak ada dalam policy
        OrderedPlan differentOrderedPlan = orderedPlan.toBuilder()
                .id("POL1-OP1")  // ID berbeda dari yang diminta (POL1-OP999)
                .build();
        when(orderedPlanRepository.findOrderedPlanByPolicyId("POL1", Sort.by("createdAt").ascending()))
                .thenReturn(Arrays.asList(differentOrderedPlan));

        // Expect SecurityException
        SecurityException exception = assertThrows(SecurityException.class, () -> {
            claimRestService.getAllCustClaims("POL1-OP999");
        });

        assertEquals("Forbidden: You are not authorized to perform this action", exception.getMessage());
    }

    // ========================== GET CLAIM BY ID ==========================

    @Test
    void testGetClaimById_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(claimRepository.findClaimById("POL1-OP1-CLAIM1")).thenReturn(claim);
        when(orderedPlanRestService.checkIfAllRejectedAndExpired(anyString())).thenReturn(false);

        ClaimResponseDTO result = claimRestService.getClaimById("POL1-OP1-CLAIM1");

        assertNotNull(result);
        assertEquals("POL1-OP1-CLAIM1", result.getId());
        assertEquals("Waiting for Review", result.getStatus());
    }

    @Test
    void testGetClaimById_NotFound() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(claimRepository.findClaimById("INVALID-ID")).thenReturn(null);

        ClaimResponseDTO result = claimRestService.getClaimById("INVALID-ID");

        assertNull(result);
    }

    @Test
    void testGetClaimById_Unauthorized() {
        when(request.getHeader("Authorization")).thenReturn(null);

        assertThrows(SecurityException.class, () -> {
            claimRestService.getClaimById("POL1-OP1-CLAIM1");
        });
    }

    // ========================== CREATE CLAIM ==========================

    @Test
    void testCreateClaim_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(claimRepository.findClaimByOrderedPlanId(anyString(), isNull()))
                .thenReturn(Collections.emptyList());
        when(orderedPlanRepository.findOrderedPlanById("POL1-OP1")).thenReturn(orderedPlan);
        when(claimRepository.save(any(Claim.class))).thenReturn(claim);
        when(orderedPlanRepository.save(any(OrderedPlan.class))).thenReturn(orderedPlan);

        ClaimResponseDTO result = claimRestService.createClaim(createClaimDTO);

        assertNotNull(result);
        assertEquals("POL1-OP1-CLAIM1", result.getId());
        verify(claimRepository, times(1)).save(any(Claim.class));
        verify(orderedPlanRepository, times(1)).save(any(OrderedPlan.class));
    }

    @Test
    void testCreateClaim_OrderedPlanNotFound() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(claimRepository.findClaimByOrderedPlanId(anyString(), isNull()))
                .thenReturn(Collections.emptyList());
        when(orderedPlanRepository.findOrderedPlanById("POL1-OP1")).thenReturn(null);

        ClaimResponseDTO result = claimRestService.createClaim(createClaimDTO);

        assertNull(result);
        verify(claimRepository, never()).save(any(Claim.class));
    }

    @Test
    void testCreateClaim_OrderedPlanExpired() {
        OrderedPlan expiredPlan = orderedPlan.toBuilder()
                .expiredDate(LocalDate.now().minusDays(1))
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(claimRepository.findClaimByOrderedPlanId(anyString(), isNull()))
                .thenReturn(Collections.emptyList());
        when(orderedPlanRepository.findOrderedPlanById("POL1-OP1")).thenReturn(expiredPlan);

        ClaimResponseDTO result = claimRestService.createClaim(createClaimDTO);

        assertNull(result);
    }

    @Test
    void testCreateClaim_MaxClaimsReached() {
        List<Claim> existingClaims = Arrays.asList(
                claim,
                claim.toBuilder().id("POL1-OP1-CLAIM2").build(),
                claim.toBuilder().id("POL1-OP1-CLAIM3").build()
        );

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(claimRepository.findClaimByOrderedPlanId(anyString(), isNull()))
                .thenReturn(existingClaims);
        when(orderedPlanRepository.findOrderedPlanById("POL1-OP1")).thenReturn(orderedPlan);

        ClaimResponseDTO result = claimRestService.createClaim(createClaimDTO);

        assertNull(result);
    }

    @Test
    void testCreateClaim_OrderedPlanStatusOrdered() {
        OrderedPlan orderedStatusPlan = orderedPlan.toBuilder()
                .status("Ordered")
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(claimRepository.findClaimByOrderedPlanId(anyString(), isNull()))
                .thenReturn(Collections.emptyList());
        when(orderedPlanRepository.findOrderedPlanById("POL1-OP1")).thenReturn(orderedStatusPlan);

        ClaimResponseDTO result = claimRestService.createClaim(createClaimDTO);

        assertNull(result);
    }

    @Test
    void testCreateClaim_HasWaitingClaim() {
        Claim waitingClaim = claim.toBuilder()
                .status("Waiting for Review")
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(claimRepository.findClaimByOrderedPlanId(anyString(), isNull()))
                .thenReturn(Arrays.asList(waitingClaim));
        when(orderedPlanRepository.findOrderedPlanById("POL1-OP1")).thenReturn(orderedPlan);

        ClaimResponseDTO result = claimRestService.createClaim(createClaimDTO);

        assertNull(result);
    }

    // ========================== PROCESS CLAIM - ACCEPT ==========================

    @Test
    void testProcessClaim_Accept_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(claimRepository.findClaimById("POL1-OP1-CLAIM1")).thenReturn(claim);
        when(claimRepository.save(any(Claim.class))).thenReturn(claim);
        when(orderedPlanRepository.save(any(OrderedPlan.class))).thenReturn(orderedPlan);
        when(policyRepository.save(any(Policy.class))).thenReturn(policy);
        when(orderedPlanRestService.checkIfAllAccepted(anyString())).thenReturn(false);
        when(orderedPlanRestService.checkIfAnyAccepted(anyString())).thenReturn(true);

        Boolean result = claimRestService.processClaim(claimAcceptDTO, null);

        assertTrue(result);
        verify(claimRepository, times(1)).save(any(Claim.class));
        verify(orderedPlanRepository, times(1)).save(any(OrderedPlan.class));
        verify(policyRepository, times(1)).save(any(Policy.class));
    }

    @Test
    void testProcessClaim_Accept_AlreadyProcessed() {
        Claim acceptedClaim = claim.toBuilder()
                .status("Accepted")
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(claimRepository.findClaimById("POL1-OP1-CLAIM1")).thenReturn(acceptedClaim);

        Boolean result = claimRestService.processClaim(claimAcceptDTO, null);

        assertFalse(result);
        verify(claimRepository, never()).save(any(Claim.class));
    }

    @Test
    void testProcessClaim_Accept_OrderedPlanExpired() {
        OrderedPlan expiredPlan = orderedPlan.toBuilder()
                .expiredDate(LocalDate.now().minusDays(1))
                .build();
        Claim claimWithExpiredPlan = claim.toBuilder()
                .orderedPlan(expiredPlan)
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(claimRepository.findClaimById("POL1-OP1-CLAIM1")).thenReturn(claimWithExpiredPlan);

        Boolean result = claimRestService.processClaim(claimAcceptDTO, null);

        assertFalse(result);
    }

    // ========================== PROCESS CLAIM - REJECT ==========================

    @Test
    void testProcessClaim_Reject_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider");
        when(claimRepository.findClaimById("POL1-OP1-CLAIM1")).thenReturn(claim);
        when(claimRepository.save(any(Claim.class))).thenReturn(claim);
        when(orderedPlanRepository.save(any(OrderedPlan.class))).thenReturn(orderedPlan);
        when(policyRepository.save(any(Policy.class))).thenReturn(policy);
        when(orderedPlanRestService.checkIfAllRejectedAndExpired(anyString())).thenReturn(false);

        Boolean result = claimRestService.processClaim(null, claimRejectDTO);

        assertTrue(result);
        verify(claimRepository, times(1)).save(any(Claim.class));
        verify(orderedPlanRepository, times(1)).save(any(OrderedPlan.class));
    }

    @Test
    void testProcessClaim_Reject_AlreadyRejected() {
        Claim rejectedClaim = claim.toBuilder()
                .status("Rejected")
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider");
        when(claimRepository.findClaimById("POL1-OP1-CLAIM1")).thenReturn(rejectedClaim);

        Boolean result = claimRestService.processClaim(null, claimRejectDTO);

        assertFalse(result);
    }

    @Test
    void testProcessClaim_Unauthorized() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");

        assertThrows(SecurityException.class, () -> {
            claimRestService.processClaim(claimAcceptDTO, null);
        });
    }

    // ========================== CHECK IF CLAIMED ==========================

    @Test
    void testCheckIfClaimed_True() {
        Claim acceptedClaim = claim.toBuilder()
                .status("Accepted")
                .build();

        when(claimRepository.findClaimByOrderedPlanId("POL1-OP1", null))
                .thenReturn(Arrays.asList(acceptedClaim));

        Boolean result = claimRestService.checkIfClaimed("POL1-OP1");

        assertTrue(result);
    }

    @Test
    void testCheckIfClaimed_False() {
        when(claimRepository.findClaimByOrderedPlanId("POL1-OP1", null))
                .thenReturn(Arrays.asList(claim));

        Boolean result = claimRestService.checkIfClaimed("POL1-OP1");

        assertFalse(result);
    }

    // ========================== CHECK IF ALL REJECTED ==========================

    @Test
    void testCheckIfAllRejected_True() {
        List<Claim> rejectedClaims = Arrays.asList(
                claim.toBuilder().status("Rejected").build(),
                claim.toBuilder().status("Rejected").build(),
                claim.toBuilder().status("Rejected").build()
        );

        when(claimRepository.findClaimByOrderedPlanId("POL1-OP1", null))
                .thenReturn(rejectedClaims);

        Boolean result = claimRestService.checkIfAllRejected("POL1-OP1");

        assertTrue(result);
    }

    @Test
    void testCheckIfAllRejected_False_HasAccepted() {
        List<Claim> claims = Arrays.asList(
                claim.toBuilder().status("Rejected").build(),
                claim.toBuilder().status("Accepted").build()
        );

        when(claimRepository.findClaimByOrderedPlanId("POL1-OP1", null))
                .thenReturn(claims);

        Boolean result = claimRestService.checkIfAllRejected("POL1-OP1");

        assertFalse(result);
    }

    @Test
    void testCheckIfAllRejected_False_LessThan3() {
        List<Claim> claims = Arrays.asList(
                claim.toBuilder().status("Rejected").build(),
                claim.toBuilder().status("Rejected").build()
        );

        when(claimRepository.findClaimByOrderedPlanId("POL1-OP1", null))
                .thenReturn(claims);

        Boolean result = claimRestService.checkIfAllRejected("POL1-OP1");

        assertFalse(result);
    }

    @Test
    void testCheckIfAllRejected_False_Empty() {
        when(claimRepository.findClaimByOrderedPlanId("POL1-OP1", null))
                .thenReturn(Collections.emptyList());

        Boolean result = claimRestService.checkIfAllRejected("POL1-OP1");

        assertFalse(result);
    }
}