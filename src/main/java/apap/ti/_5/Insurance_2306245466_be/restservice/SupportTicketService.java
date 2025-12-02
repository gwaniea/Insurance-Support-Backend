package apap.ti._5.Insurance_2306245466_be.restservice;

import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateSupportProgressDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateSupportTicketDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateTicketMessageDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportProgressResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportTicketResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportTicketDetailResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.UpdateSupportTicketStatusDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.TicketMessageResponseDTO;

import java.util.List;
import java.util.UUID;

public interface SupportTicketService {
    SupportTicketResponseDTO createTicket(CreateSupportTicketDTO dto);

    List<SupportTicketResponseDTO> getAllTickets(String userIdFilter, String statusFilter, String serviceSourceFilter);

    SupportTicketDetailResponseDTO getTicketDetail(UUID ticketId);

    SupportTicketResponseDTO updateTicketStatus(UUID ticketId, UpdateSupportTicketStatusDTO dto);

    void deleteTicket(UUID ticketId);

    SupportProgressResponseDTO addTicketProgress(UUID ticketId, CreateSupportProgressDTO dto);

    void deleteTicketProgress(UUID ticketId, UUID progressId);

    TicketMessageResponseDTO addTicketMessage(UUID ticketId, CreateTicketMessageDTO dto);

    List<TicketMessageResponseDTO> getTicketMessages(UUID ticketId);

    List<Object> getBookingOptions(String serviceSource);
}