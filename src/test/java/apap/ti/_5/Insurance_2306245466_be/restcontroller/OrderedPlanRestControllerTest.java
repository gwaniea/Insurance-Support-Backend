package apap.ti._5.Insurance_2306245466_be.restcontroller;

import apap.ti._5.Insurance_2306245466_be.restdto.orderedplan.response.OrderedPlanResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.OrderedPlanRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class OrderedPlanRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderedPlanRestService orderedPlanRestService;

    @Autowired
    private ObjectMapper objectMapper;

    private OrderedPlanResponseDTO orderedPlanResponseDTO;

    @BeforeEach
    void setUp() {
        List<String> claimsIds = new ArrayList<>();
        claimsIds.add("CLAIM-1");

        orderedPlanResponseDTO = OrderedPlanResponseDTO.builder()
                .id("OP-1")
                .status("Active")
                .expiredDate("2024-12-31")
                .insurancePlanId("INS-1")
                .policyId("POL-1")
                .claimsId(claimsIds)
                .createdAt("2024-01-01")
                .updatedAt("2024-01-01")
                .isExpired(false)
                .build();
    }

    // ========================== GET ORDERED PLAN BY POLICY ID ==========================

    @Test
    void testGetOrderedPlanByPolicyId_Success() throws Exception {
        List<OrderedPlanResponseDTO> orderedPlans = Arrays.asList(orderedPlanResponseDTO);

        // Mocking service return list
        when(orderedPlanRestService.getOrderedPlansByPolicyId("POL-1"))
                .thenReturn(orderedPlans);

        mockMvc.perform(get("/api/orderedplans")
                        .param("policyId", "POL-1"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Ordered Plan Berhasil Ditemukan"))
                .andExpect(jsonPath("$.data[0].id").value("OP-1"))
                .andExpect(jsonPath("$.data[0].policyId").value("POL-1"));

        verify(orderedPlanRestService, times(1)).getOrderedPlansByPolicyId("POL-1");
    }

    @Test
    void testGetOrderedPlanByPolicyId_NotFound() throws Exception {
        // Mocking service return null (Trigger 404 di controller)
        when(orderedPlanRestService.getOrderedPlansByPolicyId("POL-UNKNOWN"))
                .thenReturn(null);

        mockMvc.perform(get("/api/orderedplans")
                        .param("policyId", "POL-UNKNOWN"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Ordered Plan Tidak Ditemukan"));
    }

    @Test
    void testGetOrderedPlanByPolicyId_EmptyList_Success() throws Exception {
        // Skenario dimana policy ada tapi belum punya ordered plans (return empty list, bukan null)
        when(orderedPlanRestService.getOrderedPlansByPolicyId("POL-EMPTY"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/orderedplans")
                        .param("policyId", "POL-EMPTY"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    // ========================== GET ORDERED PLAN BY ID ==========================

    @Test
    void testGetOrderedPlanById_Success() throws Exception {
        // Mocking service return object
        when(orderedPlanRestService.getOrderedPlanById("OP-1"))
                .thenReturn(orderedPlanResponseDTO);

        mockMvc.perform(get("/api/orderedplans/{id}", "OP-1"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Ordered Plan Berhasil Ditemukan"))
                .andExpect(jsonPath("$.data.id").value("OP-1"));

        verify(orderedPlanRestService, times(1)).getOrderedPlanById("OP-1");
    }

    @Test
    void testGetOrderedPlanById_NotFound() throws Exception {
        // Mocking service return null (Trigger 404 di controller)
        when(orderedPlanRestService.getOrderedPlanById("OP-UNKNOWN"))
                .thenReturn(null);

        mockMvc.perform(get("/api/orderedplans/{id}", "OP-UNKNOWN"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Ordered Plan Tidak Ditemukan"));
    }
}