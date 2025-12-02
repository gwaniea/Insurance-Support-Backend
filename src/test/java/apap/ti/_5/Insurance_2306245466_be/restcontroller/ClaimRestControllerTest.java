package apap.ti._5.Insurance_2306245466_be.restcontroller;

import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.ClaimAcceptDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.ClaimRejectDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.CreateClaimDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.response.ClaimResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.ClaimRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class ClaimRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClaimRestService claimRestService;

    @Autowired
    private ObjectMapper objectMapper;

    private ClaimResponseDTO claimResponseDTO;
    private CreateClaimDTO createClaimDTO;
    private ClaimRejectDTO claimRejectDTO;
    private ClaimAcceptDTO claimAcceptDTO;

    @BeforeEach
    void setUp() {
        claimResponseDTO = ClaimResponseDTO.builder()
                .id("CLAIM-1")
                .status("Waiting for Review")
                .proof("http://proof-image.com")
                .orderedPlanId("OP-1")
                .planName("Health Plan A")
                .build();

        createClaimDTO = new CreateClaimDTO();
        createClaimDTO.setOrderedPlanId("OP-1");
        createClaimDTO.setProof("http://proof.com/img.jpg");

        claimRejectDTO = new ClaimRejectDTO();
        claimRejectDTO.setId("CLAIM-1");
        claimRejectDTO.setRejectionReason("Dokumen Kurang");
        claimRejectDTO.setRejectionDescription("Mohon upload KTP");

        claimAcceptDTO = new ClaimAcceptDTO();
        claimAcceptDTO.setId("CLAIM-1");
        claimAcceptDTO.setAcceptedNote("Dokumen Valid");
    }

    // ========================== GET ALL CLAIMS ==========================

    @Test
    void testGetAllClaims_Success() throws Exception {
        List<ClaimResponseDTO> claims = Arrays.asList(claimResponseDTO);

        when(claimRestService.getAllClaims(anyString(), anyString(), isNull()))
                .thenReturn(claims);

        mockMvc.perform(get("/api/claims")
                        .param("search", "test")
                        .param("status", "Waiting"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data claim berhasil ditemukan"))
                .andExpect(jsonPath("$.data[0].id").value("CLAIM-1"));

        verify(claimRestService, times(1)).getAllClaims("test", "Waiting", null);
    }

    @Test
    void testGetAllClaims_Empty_Success() throws Exception {
        when(claimRestService.getAllClaims(isNull(), isNull(), isNull()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/claims"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    // ========================== GET ALL CUST CLAIMS ==========================

    @Test
    void testGetAllCustClaims_Success() throws Exception {
        List<ClaimResponseDTO> claims = Arrays.asList(claimResponseDTO);

        when(claimRestService.getAllCustClaims("OP-1"))
                .thenReturn(claims);

        mockMvc.perform(get("/api/claims/customer/{orderedPlanId}", "OP-1"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Data claim berhasil ditemukan"))
                .andExpect(jsonPath("$.data[0].orderedPlanId").value("OP-1"));

        verify(claimRestService, times(1)).getAllCustClaims("OP-1");
    }

    // ========================== GET CLAIM BY ID ==========================

    @Test
    void testGetClaimById_Success() throws Exception {
        when(claimRestService.getClaimById("CLAIM-1"))
                .thenReturn(claimResponseDTO);

        mockMvc.perform(get("/api/claims/{id}", "CLAIM-1"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("CLAIM-1"));
    }

    @Test
    void testGetClaimById_NotFound() throws Exception {
        when(claimRestService.getClaimById("CLAIM-UNKNOWN"))
                .thenReturn(null);

        mockMvc.perform(get("/api/claims/{id}", "CLAIM-UNKNOWN"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Claim tidak dapat ditemukan"));
    }

    // ========================== CREATE CLAIM ==========================

    @Test
    void testCreateClaim_Success() throws Exception {
        when(claimRestService.createClaim(any(CreateClaimDTO.class)))
                .thenReturn(claimResponseDTO);

        mockMvc.perform(post("/api/claims/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createClaimDTO)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Data Claim Berhasil Dibuat"))
                .andExpect(jsonPath("$.data.id").value("CLAIM-1"));
    }

    @Test
    void testCreateClaim_ValidationError() throws Exception {
        CreateClaimDTO invalidDTO = new CreateClaimDTO();

        mockMvc.perform(post("/api/claims/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void testCreateClaim_ServiceFailure() throws Exception {
        when(claimRestService.createClaim(any(CreateClaimDTO.class)))
                .thenReturn(null);

        mockMvc.perform(post("/api/claims/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createClaimDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Claim Gagal Dibuat"));
    }

    // ========================== REJECT CLAIM ==========================

    @Test
    void testRejectClaim_Success() throws Exception {
        when(claimRestService.processClaim(isNull(), any(ClaimRejectDTO.class)))
                .thenReturn(true);

        mockMvc.perform(put("/api/claims/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimRejectDTO)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Berhasil menolak claim"));
    }

    @Test
    void testRejectClaim_ValidationError() throws Exception {
        ClaimRejectDTO invalidDTO = new ClaimRejectDTO();

        mockMvc.perform(put("/api/claims/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void testRejectClaim_ProcessFailure() throws Exception {
        when(claimRestService.processClaim(isNull(), any(ClaimRejectDTO.class)))
                .thenReturn(false);

        mockMvc.perform(put("/api/claims/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimRejectDTO)))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Gagal memproses penolakan claim"));
    }

    // ========================== ACCEPT CLAIM ==========================

    @Test
    void testAcceptClaim_Success() throws Exception {
        when(claimRestService.processClaim(any(ClaimAcceptDTO.class), isNull()))
                .thenReturn(true);

        mockMvc.perform(put("/api/claims/accept")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimAcceptDTO)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Berhasil menerima claim"));
    }

    @Test
    void testAcceptClaim_ValidationError() throws Exception {
        ClaimAcceptDTO invalidDTO = new ClaimAcceptDTO();

        mockMvc.perform(put("/api/claims/accept")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void testAcceptClaim_ProcessFailure() throws Exception {
        when(claimRestService.processClaim(any(ClaimAcceptDTO.class), isNull()))
                .thenReturn(false);

        mockMvc.perform(put("/api/claims/accept")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimAcceptDTO)))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Gagal memproses penerimaan claim"));
    }
}