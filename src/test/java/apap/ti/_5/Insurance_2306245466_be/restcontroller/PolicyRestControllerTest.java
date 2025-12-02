package apap.ti._5.Insurance_2306245466_be.restcontroller;

import apap.ti._5.Insurance_2306245466_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306245466_be.restdto.bill.request.BillCallbackDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.policy.request.CreatePolicyDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.policy.response.PolicyResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.PolicyRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class PolicyRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PolicyRestService policyRestService;

    @Autowired
    private ObjectMapper objectMapper;

    private PolicyResponseDTO policyResponseDTO;
    private CreatePolicyDTO createPolicyDTO;
    private BillCallbackDTO billCallbackDTO;

    @BeforeEach
    void setUp() {
        // Setup Response DTO
        List<String> orderedPlansId = new ArrayList<>();
        orderedPlansId.add("OP-1");

        policyResponseDTO = PolicyResponseDTO.builder()
                .id("POL-1")
                .bookingId("BOOK-123")
                .userId("USER-1")
                .startDate(LocalDate.now())
                .status("Created")
                .service(ServiceEnum.Flight)
                .totalCoverage(10000000)
                .totalPrice(500000)
                .orderedPlansId(orderedPlansId)
                .plansAmount(1)
                .createdAt("2024-01-01")
                .updatedAt("2024-01-01")
                .build();

        // Setup Create DTO
        List<String> plansId = new ArrayList<>();
        plansId.add("INS-1");

        createPolicyDTO = new CreatePolicyDTO();
        createPolicyDTO.setBookingId("BOOK-123");
        createPolicyDTO.setService(ServiceEnum.Flight);
        createPolicyDTO.setInsurancePlanId(plansId);

        // Setup Callback DTO
        billCallbackDTO = new BillCallbackDTO();
        billCallbackDTO.setBillId("BILL-1");
        billCallbackDTO.setExternalId("POL-1");
        billCallbackDTO.setStatus("PAID");
    }

    // ========================== GET ALL POLICIES ==========================

    @Test
    void testGetAllPolicies_Success() throws Exception {
        List<PolicyResponseDTO> policies = Arrays.asList(policyResponseDTO);

        when(policyRestService.getAllPolicy(any()))
                .thenReturn(policies);

        mockMvc.perform(get("/api/policies")
                        .param("search", "Created"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data policy berhasil ditemukan"))
                .andExpect(jsonPath("$.data[0].id").value("POL-1"));

        verify(policyRestService, times(1)).getAllPolicy("Created");
    }

    @Test
    void testGetAllPolicies_Empty_Success() throws Exception {
        when(policyRestService.getAllPolicy(any()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/policies"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    // ========================== GET POLICY BY ID ==========================

    @Test
    void testGetPolicyById_Success() throws Exception {
        when(policyRestService.getPolicyById("POL-1"))
                .thenReturn(policyResponseDTO);

        mockMvc.perform(get("/api/policies/{id}", "POL-1"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value("POL-1"));
    }

    @Test
    void testGetPolicyById_NotFound() throws Exception {
        when(policyRestService.getPolicyById("POL-UNKNOWN"))
                .thenReturn(null);

        mockMvc.perform(get("/api/policies/{id}", "POL-UNKNOWN"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Policy dengan ID POL-UNKNOWN tidak ditemukan"));
    }

    // ========================== CREATE POLICY ==========================

    @Test
    void testCreatePolicy_Success() throws Exception {
        when(policyRestService.createPolicy(any(CreatePolicyDTO.class)))
                .thenReturn(policyResponseDTO);

        mockMvc.perform(post("/api/policies/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createPolicyDTO)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Policy berhasil dibuat"))
                .andExpect(jsonPath("$.data.id").value("POL-1"));
    }

    @Test
    void testCreatePolicy_ValidationError() throws Exception {
        CreatePolicyDTO invalidDTO = new CreatePolicyDTO(); // Kosong, kena validasi @NotNull/@NotBlank

        mockMvc.perform(post("/api/policies/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreatePolicy_ServiceFailure() throws Exception {
        // Service return null jika validasi bisnis gagal (misal booking ID tidak valid)
        when(policyRestService.createPolicy(any(CreatePolicyDTO.class)))
                .thenReturn(null);

        mockMvc.perform(post("/api/policies/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createPolicyDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest()) // Controller return 400 jika null
                .andExpect(jsonPath("$.message").value("Gagal membuat policy"));
    }

    // ========================== HANDLE PAYMENT CALLBACK ==========================

    @Test
    void testHandlePaymentCallback_Success() throws Exception {
        // Service return true jika update status berhasil
        when(policyRestService.updatePolicyStatusFromCallback("BILL-1", "PAID", "POL-1"))
                .thenReturn(true);

        mockMvc.perform(post("/api/policies/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(billCallbackDTO)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Callback processed successfully"))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testHandlePaymentCallback_NotFoundOrInvalid() throws Exception {
        // Service return false jika policy tidak ditemukan atau status invalid
        when(policyRestService.updatePolicyStatusFromCallback(anyString(), anyString(), anyString()))
                .thenReturn(false);

        mockMvc.perform(post("/api/policies/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(billCallbackDTO)))
                .andDo(print())
                .andExpect(status().isNotFound()) // Controller return 404 jika false
                .andExpect(jsonPath("$.message").value("Policy tidak ditemukan atau status tidak valid"));
    }
}