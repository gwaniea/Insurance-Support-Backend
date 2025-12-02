package apap.ti._5.Insurance_2306245466_be.restcontroller;

import apap.ti._5.Insurance_2306245466_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateSupportTicketDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateSupportProgressDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateTicketMessageDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportProgressResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportTicketDetailResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportTicketResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.TicketMessageResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.SupportTicketService;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.UpdateSupportTicketStatusDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/support-tickets")
public class SupportTicketRestController {

    @Autowired
    private SupportTicketService supportTicketService;

    // Membuat support ticket baru terkait masalah pemesanan atau layanan.
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<SupportTicketResponseDTO>> createTicket(
            @Valid @RequestBody CreateSupportTicketDTO dto,
            BindingResult bindingResult) {

        var baseResponse = new BaseResponseDTO<SupportTicketResponseDTO>();

        if (bindingResult.hasErrors()) {
            String errorMessages = bindingResult.getFieldErrors().stream()
                    .map(e -> e.getDefaultMessage())
                    .collect(Collectors.joining(", "));
            baseResponse.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponse.setMessage(errorMessages);
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.BAD_REQUEST);
        }

        try {
            SupportTicketResponseDTO response = supportTicketService.createTicket(dto);
            baseResponse.setData(response);
            baseResponse.setMessage("Support Ticket berhasil dibuat.");
            baseResponse.setStatus(HttpStatus.CREATED.value());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.CREATED);
        } catch (SecurityException e) {
            baseResponse.setStatus(HttpStatus.FORBIDDEN.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            baseResponse.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponse.setMessage("Gagal membuat tiket: " + e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.BAD_REQUEST);
        }
    }

    // Mengambil daftar tiket bantuan dengan opsi filter berdasarkan user, status, atau sumber layanan.
    @GetMapping
    public ResponseEntity<BaseResponseDTO<List<SupportTicketResponseDTO>>> getAllTickets(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String serviceSource) {

        var baseResponse = new BaseResponseDTO<List<SupportTicketResponseDTO>>();

        try {
            List<SupportTicketResponseDTO> tickets = supportTicketService.getAllTickets(userId, status, serviceSource);

            baseResponse.setData(tickets);
            baseResponse.setMessage("Daftar tiket berhasil diambil.");
            baseResponse.setStatus(HttpStatus.OK.value());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.OK);

        } catch (Exception e) {
            baseResponse.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponse.setMessage("Gagal mengambil tiket: " + e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Mengambil detail lengkap dari sebuah tiket bantuan, termasuk riwayat pesan dan progress.
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<SupportTicketDetailResponseDTO>> getTicketDetail(@PathVariable UUID id) {
        var baseResponse = new BaseResponseDTO<SupportTicketDetailResponseDTO>();

        try {
            SupportTicketDetailResponseDTO detail = supportTicketService.getTicketDetail(id);

            baseResponse.setStatus(HttpStatus.OK.value());
            baseResponse.setMessage("Detail tiket berhasil diambil.");
            baseResponse.setData(detail);
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.OK);

        } catch (IllegalArgumentException e) {
            baseResponse.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            baseResponse.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponse.setMessage("Terjadi kesalahan internal: " + e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Memperbarui status tiket bantuan (misalnya mengubah dari Open ke In Progress atau Closed).
    @PatchMapping("/{id}/status")
    public ResponseEntity<BaseResponseDTO<SupportTicketResponseDTO>> updateTicketStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSupportTicketStatusDTO dto,
            BindingResult bindingResult) {

        var baseResponse = new BaseResponseDTO<SupportTicketResponseDTO>();

        if (bindingResult.hasErrors()) {
            String errorMessages = bindingResult.getFieldErrors().stream()
                    .map(e -> e.getDefaultMessage())
                    .collect(Collectors.joining(", "));
            baseResponse.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponse.setMessage(errorMessages);
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.BAD_REQUEST);
        }

        try {
            SupportTicketResponseDTO updatedTicket = supportTicketService.updateTicketStatus(id, dto);

            baseResponse.setStatus(HttpStatus.OK.value());
            baseResponse.setMessage("Status tiket berhasil diperbarui.");
            baseResponse.setData(updatedTicket);
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.OK);

        } catch (SecurityException e) {
            baseResponse.setStatus(HttpStatus.FORBIDDEN.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException | IllegalStateException e) {
            baseResponse.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponse.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponse.setMessage("Terjadi kesalahan internal: " + e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Menghapus tiket bantuan berdasarkan ID (hanya berlaku jika status masih Open).
    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<String>> deleteTicket(@PathVariable UUID id) {
        var baseResponse = new BaseResponseDTO<String>();

        try {
            supportTicketService.deleteTicket(id);

            baseResponse.setStatus(HttpStatus.OK.value());
            baseResponse.setMessage("Tiket berhasil dihapus.");
            baseResponse.setData(null);
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.OK);

        } catch (SecurityException e) {
            baseResponse.setStatus(HttpStatus.FORBIDDEN.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.FORBIDDEN);

        } catch (IllegalArgumentException e) {
            baseResponse.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.NOT_FOUND);

        } catch (IllegalStateException e) {
            baseResponse.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.BAD_REQUEST);

        } catch (Exception e) {
            baseResponse.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponse.setMessage("Terjadi kesalahan internal: " + e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Menambahkan entri progress baru untuk melacak perkembangan penanganan tiket.
    @PostMapping("/{id}/progress")
    public ResponseEntity<BaseResponseDTO<SupportProgressResponseDTO>> addTicketProgress(
            @PathVariable UUID id,
            @Valid @RequestBody CreateSupportProgressDTO dto,
            BindingResult bindingResult) {

        var baseResponse = new BaseResponseDTO<SupportProgressResponseDTO>();

        if (bindingResult.hasErrors()) {
            String errorMessages = bindingResult.getFieldErrors().stream()
                    .map(e -> e.getDefaultMessage())
                    .collect(Collectors.joining(", "));
            baseResponse.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponse.setMessage(errorMessages);
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.BAD_REQUEST);
        }

        try {
            SupportProgressResponseDTO response = supportTicketService.addTicketProgress(id, dto);

            baseResponse.setStatus(HttpStatus.CREATED.value());
            baseResponse.setMessage("Progress berhasil ditambahkan.");
            baseResponse.setData(response);
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.CREATED);

        } catch (SecurityException e) {
            baseResponse.setStatus(HttpStatus.FORBIDDEN.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException | IllegalStateException e) {
            baseResponse.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponse.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponse.setMessage("Terjadi kesalahan internal: " + e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Menghapus entri progress tertentu dari sebuah tiket.
    @DeleteMapping("/{id}/progress/{progressId}")
    public ResponseEntity<BaseResponseDTO<String>> deleteTicketProgress(
            @PathVariable UUID id,
            @PathVariable UUID progressId) {

        var baseResponse = new BaseResponseDTO<String>();

        try {
            supportTicketService.deleteTicketProgress(id, progressId);

            baseResponse.setStatus(HttpStatus.OK.value());
            baseResponse.setMessage("Progress berhasil dihapus.");
            baseResponse.setData(null);
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.OK);

        } catch (SecurityException e) {
            baseResponse.setStatus(HttpStatus.FORBIDDEN.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException e) {
            baseResponse.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            baseResponse.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponse.setMessage("Terjadi kesalahan internal: " + e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Mengirimkan pesan baru ke dalam percakapan tiket bantuan.
    @PostMapping("/{id}/messages")
    public ResponseEntity<BaseResponseDTO<TicketMessageResponseDTO>> addTicketMessage(
            @PathVariable UUID id,
            @Valid @RequestBody CreateTicketMessageDTO dto,
            BindingResult bindingResult) {

        var baseResponse = new BaseResponseDTO<TicketMessageResponseDTO>();

        if (bindingResult.hasErrors()) {
            String errorMessages = bindingResult.getFieldErrors().stream()
                    .map(e -> e.getDefaultMessage())
                    .collect(Collectors.joining(", "));
            baseResponse.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponse.setMessage(errorMessages);
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.BAD_REQUEST);
        }

        try {
            TicketMessageResponseDTO response = supportTicketService.addTicketMessage(id, dto);

            baseResponse.setStatus(HttpStatus.CREATED.value());
            baseResponse.setMessage("Pesan berhasil dikirim.");
            baseResponse.setData(response);
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.CREATED);

        } catch (SecurityException e) {
            baseResponse.setStatus(HttpStatus.FORBIDDEN.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException e) {
            baseResponse.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            baseResponse.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponse.setMessage("Terjadi kesalahan internal: " + e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Mengambil daftar semua pesan percakapan yang terdapat dalam sebuah tiket bantuan.
    @GetMapping("/{id}/messages")
    public ResponseEntity<BaseResponseDTO<List<TicketMessageResponseDTO>>> getTicketMessages(@PathVariable UUID id) {
        var baseResponse = new BaseResponseDTO<List<TicketMessageResponseDTO>>();

        try {
            List<TicketMessageResponseDTO> messages = supportTicketService.getTicketMessages(id);

            baseResponse.setStatus(HttpStatus.OK.value());
            baseResponse.setMessage("Daftar pesan berhasil diambil.");
            baseResponse.setData(messages);
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.OK);

        } catch (SecurityException e) {
            baseResponse.setStatus(HttpStatus.FORBIDDEN.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.FORBIDDEN);
        } catch (IllegalArgumentException e) {
            baseResponse.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponse.setMessage(e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            baseResponse.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponse.setMessage("Terjadi kesalahan internal: " + e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Mengambil daftar opsi booking (baik internal polis maupun eksternal) yang valid untuk dikaitkan saat membuat tiket.
    @GetMapping("/bookings-options")
    public ResponseEntity<BaseResponseDTO<List<Object>>> getBookingOptions(
            @RequestParam String serviceSource) {

        var baseResponse = new BaseResponseDTO<List<Object>>();
        try {
            List<Object> bookings = supportTicketService.getBookingOptions(serviceSource);

            baseResponse.setData(bookings);
            baseResponse.setMessage("Data booking berhasil diambil.");
            baseResponse.setStatus(HttpStatus.OK.value());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.OK);
        } catch (Exception e) {
            baseResponse.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponse.setMessage("Gagal mengambil data booking: " + e.getMessage());
            baseResponse.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}