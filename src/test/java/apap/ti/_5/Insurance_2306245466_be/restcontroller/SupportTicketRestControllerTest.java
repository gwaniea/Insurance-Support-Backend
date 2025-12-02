package apap.ti._5.Insurance_2306245466_be.restcontroller;

import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateSupportProgressDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateSupportTicketDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateTicketMessageDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.UpdateSupportTicketStatusDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportProgressResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportTicketDetailResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportTicketResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.TicketMessageResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.SupportTicketService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class SupportTicketRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SupportTicketService supportTicketService;

    @Autowired
    private ObjectMapper objectMapper;

    private CreateSupportTicketDTO createTicketDTO;
    private SupportTicketResponseDTO ticketResponseDTO;
    private SupportTicketDetailResponseDTO ticketDetailResponseDTO;
    private UpdateSupportTicketStatusDTO updateStatusDTO;
    private CreateSupportProgressDTO createProgressDTO;
    private SupportProgressResponseDTO progressResponseDTO;
    private CreateTicketMessageDTO createMessageDTO;
    private TicketMessageResponseDTO messageResponseDTO;
    private UUID ticketId;
    private UUID progressId;

    @BeforeEach
    void setUp() {
        ticketId = UUID.randomUUID();
        progressId = UUID.randomUUID();

        // Setup Create DTO
        createTicketDTO = new CreateSupportTicketDTO();
        createTicketDTO.setSubject("Masalah Pembayaran");
        createTicketDTO.setExternalServiceSource("Flight");
        createTicketDTO.setExternalBookingId("BOOK-001");
        createTicketDTO.setMessageBody("Saya tidak bisa bayar.");

        // Setup Response DTO
        ticketResponseDTO = SupportTicketResponseDTO.builder()
                .id(ticketId.toString())
                .userId("USER-1")
                .subject("Masalah Pembayaran")
                .status("Open")
                .externalServiceSource("Flight")
                .externalBookingId("BOOK-001")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Setup Detail Response DTO
        ticketDetailResponseDTO = SupportTicketDetailResponseDTO.builder()
                .id(ticketId)
                .userId("USER-1")
                .subject("Masalah Pembayaran")
                .status("Open")
                .externalServiceSource("Flight")
                .externalBookingId("BOOK-001")
                .messages(new ArrayList<>())
                .progressHistory(new ArrayList<>())
                .bookingInfo(Collections.singletonMap("info", "Dummy Booking Data"))
                .build();

        // Setup Update Status DTO
        updateStatusDTO = new UpdateSupportTicketStatusDTO();
        updateStatusDTO.setStatus("Closed");

        // Setup Progress DTOs
        createProgressDTO = new CreateSupportProgressDTO("Tiket sedang diproses");
        progressResponseDTO = SupportProgressResponseDTO.builder()
                .id(progressId)
                .text("Tiket sedang diproses")
                .role("Superadmin")
                .userId("ADMIN-1")
                .createdAt(LocalDateTime.now())
                .build();

        // Setup Message DTOs
        createMessageDTO = new CreateTicketMessageDTO("Pesan tambahan");
        messageResponseDTO = TicketMessageResponseDTO.builder()
                .id(UUID.randomUUID())
                .senderId("USER-1")
                .messageBody("Pesan tambahan")
                .createdAt(LocalDateTime.now())
                .build();
    }

    // ========================== CREATE TICKET ==========================

    @Test
    void testCreateTicket_Success() throws Exception {
        when(supportTicketService.createTicket(any(CreateSupportTicketDTO.class)))
                .thenReturn(ticketResponseDTO);

        mockMvc.perform(post("/api/support-tickets/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTicketDTO)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Support Ticket berhasil dibuat."))
                .andExpect(jsonPath("$.data.subject").value("Masalah Pembayaran"));
    }

    @Test
    void testCreateTicket_ValidationError() throws Exception {
        CreateSupportTicketDTO invalidDTO = new CreateSupportTicketDTO(); // Empty fields

        mockMvc.perform(post("/api/support-tickets/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void testCreateTicket_SecurityException() throws Exception {
        when(supportTicketService.createTicket(any(CreateSupportTicketDTO.class)))
                .thenThrow(new SecurityException("Forbidden access"));

        mockMvc.perform(post("/api/support-tickets/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTicketDTO)))
                .andDo(print())
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Forbidden access"));
    }

    @Test
    void testCreateTicket_GeneralException() throws Exception {
        when(supportTicketService.createTicket(any(CreateSupportTicketDTO.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(post("/api/support-tickets/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTicketDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest()) // Controller catches general Exception as 400
                .andExpect(jsonPath("$.message").value("Gagal membuat tiket: Unexpected error"));
    }

    // ========================== GET ALL TICKETS ==========================

    @Test
    void testGetAllTickets_Success() throws Exception {
        List<SupportTicketResponseDTO> tickets = Arrays.asList(ticketResponseDTO);

        when(supportTicketService.getAllTickets(any(), any(), any()))
                .thenReturn(tickets);

        mockMvc.perform(get("/api/support-tickets")
                        .param("status", "Open"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].id").value(ticketId.toString()));
    }

    @Test
    void testGetAllTickets_Exception() throws Exception {
        when(supportTicketService.getAllTickets(any(), any(), any()))
                .thenThrow(new RuntimeException("DB Error"));

        mockMvc.perform(get("/api/support-tickets"))
                .andDo(print())
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Gagal mengambil tiket: DB Error"));
    }

    // ========================== GET TICKET DETAIL ==========================

    @Test
    void testGetTicketDetail_Success() throws Exception {
        when(supportTicketService.getTicketDetail(ticketId))
                .thenReturn(ticketDetailResponseDTO);

        mockMvc.perform(get("/api/support-tickets/{id}", ticketId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(ticketId.toString()));
    }

    @Test
    void testGetTicketDetail_NotFound() throws Exception {
        when(supportTicketService.getTicketDetail(any(UUID.class)))
                .thenThrow(new IllegalArgumentException("Ticket not found"));

        mockMvc.perform(get("/api/support-tickets/{id}", UUID.randomUUID()))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Ticket not found"));
    }

    @Test
    void testGetTicketDetail_Exception() throws Exception {
        when(supportTicketService.getTicketDetail(any(UUID.class)))
                .thenThrow(new RuntimeException("Internal Error"));

        mockMvc.perform(get("/api/support-tickets/{id}", UUID.randomUUID()))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    // ========================== UPDATE TICKET STATUS ==========================

    @Test
    void testUpdateTicketStatus_Success() throws Exception {
        SupportTicketResponseDTO updatedTicket = ticketResponseDTO;
        updatedTicket.setStatus("Closed");

        when(supportTicketService.updateTicketStatus(eq(ticketId), any(UpdateSupportTicketStatusDTO.class)))
                .thenReturn(updatedTicket);

        mockMvc.perform(patch("/api/support-tickets/{id}/status", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateStatusDTO)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Status tiket berhasil diperbarui."))
                .andExpect(jsonPath("$.data.status").value("Closed"));
    }

    @Test
    void testUpdateTicketStatus_Forbidden() throws Exception {
        when(supportTicketService.updateTicketStatus(eq(ticketId), any(UpdateSupportTicketStatusDTO.class)))
                .thenThrow(new SecurityException("Forbidden access"));

        mockMvc.perform(patch("/api/support-tickets/{id}/status", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateStatusDTO)))
                .andDo(print())
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Forbidden access"));
    }

    @Test
    void testUpdateTicketStatus_InvalidStatus() throws Exception {
        UpdateSupportTicketStatusDTO invalidStatusDTO = new UpdateSupportTicketStatusDTO();
        invalidStatusDTO.setStatus("InvalidStatus"); // Regex fail

        mockMvc.perform(patch("/api/support-tickets/{id}/status", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidStatusDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateTicketStatus_IllegalState() throws Exception {
        when(supportTicketService.updateTicketStatus(eq(ticketId), any(UpdateSupportTicketStatusDTO.class)))
                .thenThrow(new IllegalStateException("Invalid transition"));

        mockMvc.perform(patch("/api/support-tickets/{id}/status", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateStatusDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid transition"));
    }

    @Test
    void testUpdateTicketStatus_Exception() throws Exception {
        when(supportTicketService.updateTicketStatus(eq(ticketId), any(UpdateSupportTicketStatusDTO.class)))
                .thenThrow(new RuntimeException("System Error"));

        mockMvc.perform(patch("/api/support-tickets/{id}/status", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateStatusDTO)))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    // ========================== DELETE TICKET ==========================

    @Test
    void testDeleteTicket_Success() throws Exception {
        doNothing().when(supportTicketService).deleteTicket(ticketId);

        mockMvc.perform(delete("/api/support-tickets/{id}", ticketId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Tiket berhasil dihapus."));
    }

    @Test
    void testDeleteTicket_SecurityException() throws Exception {
        doThrow(new SecurityException("Not Owner")).when(supportTicketService).deleteTicket(ticketId);

        mockMvc.perform(delete("/api/support-tickets/{id}", ticketId))
                .andDo(print())
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Not Owner"));
    }

    @Test
    void testDeleteTicket_NotFound() throws Exception {
        doThrow(new IllegalArgumentException("Ticket not found")).when(supportTicketService).deleteTicket(ticketId);

        mockMvc.perform(delete("/api/support-tickets/{id}", ticketId))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Ticket not found"));
    }

    @Test
    void testDeleteTicket_IllegalState() throws Exception {
        doThrow(new IllegalStateException("Cannot delete ticket"))
                .when(supportTicketService).deleteTicket(ticketId);

        mockMvc.perform(delete("/api/support-tickets/{id}", ticketId))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot delete ticket"));
    }

    @Test
    void testDeleteTicket_Exception() throws Exception {
        doThrow(new RuntimeException("Error")).when(supportTicketService).deleteTicket(ticketId);

        mockMvc.perform(delete("/api/support-tickets/{id}", ticketId))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    // ========================== ADD PROGRESS ==========================

    @Test
    void testAddTicketProgress_Success() throws Exception {
        when(supportTicketService.addTicketProgress(eq(ticketId), any(CreateSupportProgressDTO.class)))
                .thenReturn(progressResponseDTO);

        mockMvc.perform(post("/api/support-tickets/{id}/progress", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createProgressDTO)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Progress berhasil ditambahkan."))
                .andExpect(jsonPath("$.data.text").value("Tiket sedang diproses"));
    }

    @Test
    void testAddTicketProgress_ValidationError() throws Exception {
        CreateSupportProgressDTO invalid = new CreateSupportProgressDTO(); // Empty

        mockMvc.perform(post("/api/support-tickets/{id}/progress", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void testAddTicketProgress_SecurityException() throws Exception {
        when(supportTicketService.addTicketProgress(eq(ticketId), any(CreateSupportProgressDTO.class)))
                .thenThrow(new SecurityException("Customer cannot add progress"));

        mockMvc.perform(post("/api/support-tickets/{id}/progress", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createProgressDTO)))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    @Test
    void testAddTicketProgress_IllegalArgs() throws Exception {
        when(supportTicketService.addTicketProgress(eq(ticketId), any(CreateSupportProgressDTO.class)))
                .thenThrow(new IllegalArgumentException("Ticket not found"));

        mockMvc.perform(post("/api/support-tickets/{id}/progress", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createProgressDTO)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void testAddTicketProgress_Exception() throws Exception {
        when(supportTicketService.addTicketProgress(eq(ticketId), any(CreateSupportProgressDTO.class)))
                .thenThrow(new RuntimeException("Error"));

        mockMvc.perform(post("/api/support-tickets/{id}/progress", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createProgressDTO)))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    // ========================== DELETE PROGRESS ==========================

    @Test
    void testDeleteTicketProgress_Success() throws Exception {
        doNothing().when(supportTicketService).deleteTicketProgress(ticketId, progressId);

        mockMvc.perform(delete("/api/support-tickets/{id}/progress/{progressId}", ticketId, progressId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Progress berhasil dihapus."));
    }

    @Test
    void testDeleteTicketProgress_SecurityException() throws Exception {
        doThrow(new SecurityException("Forbidden")).when(supportTicketService).deleteTicketProgress(ticketId, progressId);

        mockMvc.perform(delete("/api/support-tickets/{id}/progress/{progressId}", ticketId, progressId))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    @Test
    void testDeleteTicketProgress_NotFound() throws Exception {
        doThrow(new IllegalArgumentException("Not found")).when(supportTicketService).deleteTicketProgress(ticketId, progressId);

        mockMvc.perform(delete("/api/support-tickets/{id}/progress/{progressId}", ticketId, progressId))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteTicketProgress_Exception() throws Exception {
        doThrow(new RuntimeException("Error")).when(supportTicketService).deleteTicketProgress(ticketId, progressId);

        mockMvc.perform(delete("/api/support-tickets/{id}/progress/{progressId}", ticketId, progressId))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    // ========================== ADD MESSAGE ==========================

    @Test
    void testAddTicketMessage_Success() throws Exception {
        when(supportTicketService.addTicketMessage(eq(ticketId), any(CreateTicketMessageDTO.class)))
                .thenReturn(messageResponseDTO);

        mockMvc.perform(post("/api/support-tickets/{id}/messages", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createMessageDTO)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Pesan berhasil dikirim."))
                .andExpect(jsonPath("$.data.messageBody").value("Pesan tambahan"));
    }

    @Test
    void testAddTicketMessage_ValidationError() throws Exception {
        CreateTicketMessageDTO invalid = new CreateTicketMessageDTO();

        mockMvc.perform(post("/api/support-tickets/{id}/messages", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void testAddTicketMessage_SecurityException() throws Exception {
        when(supportTicketService.addTicketMessage(eq(ticketId), any(CreateTicketMessageDTO.class)))
                .thenThrow(new SecurityException("Forbidden"));

        mockMvc.perform(post("/api/support-tickets/{id}/messages", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createMessageDTO)))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    @Test
    void testAddTicketMessage_NotFound() throws Exception {
        when(supportTicketService.addTicketMessage(eq(ticketId), any(CreateTicketMessageDTO.class)))
                .thenThrow(new IllegalArgumentException("Ticket not found"));

        mockMvc.perform(post("/api/support-tickets/{id}/messages", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createMessageDTO)))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void testAddTicketMessage_Exception() throws Exception {
        when(supportTicketService.addTicketMessage(eq(ticketId), any(CreateTicketMessageDTO.class)))
                .thenThrow(new RuntimeException("Error"));

        mockMvc.perform(post("/api/support-tickets/{id}/messages", ticketId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createMessageDTO)))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    // ========================== GET MESSAGES ==========================

    @Test
    void testGetTicketMessages_Success() throws Exception {
        List<TicketMessageResponseDTO> messages = Collections.singletonList(messageResponseDTO);

        when(supportTicketService.getTicketMessages(ticketId))
                .thenReturn(messages);

        mockMvc.perform(get("/api/support-tickets/{id}/messages", ticketId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].messageBody").value("Pesan tambahan"));
    }

    @Test
    void testGetTicketMessages_SecurityException() throws Exception {
        when(supportTicketService.getTicketMessages(ticketId))
                .thenThrow(new SecurityException("Forbidden"));

        mockMvc.perform(get("/api/support-tickets/{id}/messages", ticketId))
                .andDo(print())
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetTicketMessages_NotFound() throws Exception {
        when(supportTicketService.getTicketMessages(ticketId))
                .thenThrow(new IllegalArgumentException("Not found"));

        mockMvc.perform(get("/api/support-tickets/{id}/messages", ticketId))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetTicketMessages_Exception() throws Exception {
        when(supportTicketService.getTicketMessages(ticketId))
                .thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/support-tickets/{id}/messages", ticketId))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }

    // ========================== GET BOOKING OPTIONS ==========================

    @Test
    void testGetBookingOptions_Success() throws Exception {
        List<Object> bookings = new ArrayList<>();
        bookings.add("Booking 1");

        when(supportTicketService.getBookingOptions("Flight"))
                .thenReturn(bookings);

        mockMvc.perform(get("/api/support-tickets/bookings-options")
                        .param("serviceSource", "Flight"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0]").value("Booking 1"));
    }

    @Test
    void testGetBookingOptions_Exception() throws Exception {
        when(supportTicketService.getBookingOptions("Flight"))
                .thenThrow(new RuntimeException("Error"));

        mockMvc.perform(get("/api/support-tickets/bookings-options")
                        .param("serviceSource", "Flight"))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }
}