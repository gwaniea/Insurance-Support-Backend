package apap.ti._5.Insurance_2306245466_be.restcontroller;

import apap.ti._5.Insurance_2306245466_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.request.InsurancePlanCreateDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.request.InsurancePlanUpdateDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.response.InsurancePlanResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.InsurancePlanRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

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
public class InsurancePlanRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InsurancePlanRestService insurancePlanRestService;

    @Autowired
    private ObjectMapper objectMapper;

    private InsurancePlanResponseDTO insurancePlanResponseDTO;
    private InsurancePlanCreateDTO insurancePlanCreateDTO;
    private InsurancePlanUpdateDTO insurancePlanUpdateDTO;

    @BeforeEach
    void setUp() {
        // Setup DTO Response
        List<ServiceEnum> services = new ArrayList<>();
        services.add(ServiceEnum.Flight);

        insurancePlanResponseDTO = InsurancePlanResponseDTO.builder()
                .id("INS-1")
                .providerId("PROV-1")
                .planName("Safe Flight Plus")
                .price(500000)
                .coverage(10000000)
                .coverageDetails("Cover kecelakaan dan delay")
                .applicableService(services)
                .expiredByDays(30)
                .createdAt("2024-01-01")
                .updatedAt("2024-01-01")
                .build();

        // Setup Create DTO
        insurancePlanCreateDTO = new InsurancePlanCreateDTO();
        insurancePlanCreateDTO.setPlanName("Safe Flight Plus");
        insurancePlanCreateDTO.setPrice(500000);
        insurancePlanCreateDTO.setCoverage(10000000);
        insurancePlanCreateDTO.setCoverageDetails("Cover kecelakaan dan delay");
        insurancePlanCreateDTO.setApplicableService(services);
        insurancePlanCreateDTO.setExpiredByDays(30);

        // Setup Update DTO
        insurancePlanUpdateDTO = new InsurancePlanUpdateDTO();
        insurancePlanUpdateDTO.setId("INS-1");
        insurancePlanUpdateDTO.setPlanName("Safe Flight Plus Updated");
        insurancePlanUpdateDTO.setPrice(600000);
        insurancePlanUpdateDTO.setCoverage(12000000);
        insurancePlanUpdateDTO.setCoverageDetails("Updated details");
        insurancePlanUpdateDTO.setApplicableService(services);
        insurancePlanUpdateDTO.setExpiredByDays(45);
    }

    // ========================== GET ALL INSURANCE PLANS ==========================

    @Test
    void testGetAllInsurancePlans_Success() throws Exception {
        List<InsurancePlanResponseDTO> plans = Arrays.asList(insurancePlanResponseDTO);

        when(insurancePlanRestService.getAllInsurancePlan(any()))
                .thenReturn(plans);

        mockMvc.perform(get("/api/insuranceplans")
                        .param("search", "Flight"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data insurance plan berhasil ditemukan"))
                .andExpect(jsonPath("$.data[0].id").value("INS-1"))
                .andExpect(jsonPath("$.data[0].planName").value("Safe Flight Plus"));

        verify(insurancePlanRestService, times(1)).getAllInsurancePlan("Flight");
    }

    @Test
    void testGetAllInsurancePlans_Empty_Success() throws Exception {
        when(insurancePlanRestService.getAllInsurancePlan(any()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/insuranceplans"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    // ========================== GET INSURANCE PLAN BY ID ==========================

    @Test
    void testGetInsurancePlanById_Success() throws Exception {
        when(insurancePlanRestService.getInsurancePlanById("INS-1"))
                .thenReturn(insurancePlanResponseDTO);

        mockMvc.perform(get("/api/insuranceplans/{id}", "INS-1"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("INS-1"));
    }

    @Test
    void testGetInsurancePlanById_NotFound() throws Exception {
        when(insurancePlanRestService.getInsurancePlanById("INS-UNKNOWN"))
                .thenReturn(null);

        mockMvc.perform(get("/api/insuranceplans/{id}", "INS-UNKNOWN"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Insurance plan tidak ditemukan"));
    }

    // ========================== CREATE INSURANCE PLAN ==========================

    @Test
    void testCreateInsurancePlan_Success() throws Exception {
        when(insurancePlanRestService.createInsurancePlan(any(InsurancePlanCreateDTO.class)))
                .thenReturn(insurancePlanResponseDTO);

        mockMvc.perform(post("/api/insuranceplans/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(insurancePlanCreateDTO)))
                .andDo(print())
                .andExpect(status().isOk()) // Controller Anda mengembalikan OK (200), bukan Created (201)
                .andExpect(jsonPath("$.message").value("Insurance Plan berhasil dibuat"))
                .andExpect(jsonPath("$.data.id").value("INS-1"));
    }

    @Test
    void testCreateInsurancePlan_ValidationError() throws Exception {
        InsurancePlanCreateDTO invalidDTO = new InsurancePlanCreateDTO(); // Kosong, harusnya kena validasi @NotNull/@NotBlank

        mockMvc.perform(post("/api/insuranceplans/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateInsurancePlan_ServiceFailure() throws Exception {
        // Simulasi service return null (misal ada logic bisnis yang gagal)
        when(insurancePlanRestService.createInsurancePlan(any(InsurancePlanCreateDTO.class)))
                .thenReturn(null);

        mockMvc.perform(post("/api/insuranceplans/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(insurancePlanCreateDTO)))
                .andDo(print())
                .andExpect(status().isNotFound()) // Controller Anda mengembalikan NOT_FOUND jika result null
                .andExpect(jsonPath("$.message").value("Gagal membuat Insurance Plan"));
    }

    // ========================== UPDATE INSURANCE PLAN ==========================

    @Test
    void testUpdateInsurancePlan_Success() throws Exception {
        // Mock return updated DTO
        InsurancePlanResponseDTO updatedResponse = InsurancePlanResponseDTO.builder()
                .id("INS-1")
                .planName("Safe Flight Plus Updated")
                .build();

        when(insurancePlanRestService.updateInsurancePlan(any(InsurancePlanUpdateDTO.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/insuranceplans/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(insurancePlanUpdateDTO)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Insurance Plan berhasil diperbarui"))
                .andExpect(jsonPath("$.data.planName").value("Safe Flight Plus Updated"));
    }

    @Test
    void testUpdateInsurancePlan_ValidationError() throws Exception {
        InsurancePlanUpdateDTO invalidDTO = new InsurancePlanUpdateDTO(); // Field kosong

        mockMvc.perform(put("/api/insuranceplans/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateInsurancePlan_NotFound() throws Exception {
        // Simulasi update gagal karena ID tidak ditemukan (service return null)
        when(insurancePlanRestService.updateInsurancePlan(any(InsurancePlanUpdateDTO.class)))
                .thenReturn(null);

        mockMvc.perform(put("/api/insuranceplans/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(insurancePlanUpdateDTO)))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Gagal memperbarui Insurance Plan"));
    }

    // ========================== DELETE INSURANCE PLAN ==========================

    @Test
    void testDeleteInsurancePlan_Success() throws Exception {
        when(insurancePlanRestService.deleteInsurancePlan("INS-1"))
                .thenReturn(true);

        mockMvc.perform(delete("/api/insuranceplans/delete/{id}", "INS-1"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Insurance Plan berhasil dihapus"))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testDeleteInsurancePlan_NotFound() throws Exception {
        // Service return null jika ID tidak ditemukan
        when(insurancePlanRestService.deleteInsurancePlan("INS-UNKNOWN"))
                .thenReturn(null);

        mockMvc.perform(delete("/api/insuranceplans/delete/{id}", "INS-UNKNOWN"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Gagal menghapus Insurance Plan"));
    }

    @Test
    void testDeleteInsurancePlan_BadRequest_ActivePlans() throws Exception {
        // Service return false jika plan masih aktif (ada ordered plans)
        when(insurancePlanRestService.deleteInsurancePlan("INS-ACTIVE"))
                .thenReturn(false);

        mockMvc.perform(delete("/api/insuranceplans/delete/{id}", "INS-ACTIVE"))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insurance Plan tidak dapat dihapus sebab memiliki ordered plans yang masih aktif"));
    }
}