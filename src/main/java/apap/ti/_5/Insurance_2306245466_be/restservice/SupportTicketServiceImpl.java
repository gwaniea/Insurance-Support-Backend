package apap.ti._5.Insurance_2306245466_be.restservice;

import apap.ti._5.Insurance_2306245466_be.model.*;
import apap.ti._5.Insurance_2306245466_be.repository.*;
import apap.ti._5.Insurance_2306245466_be.restdto.external.*;
import apap.ti._5.Insurance_2306245466_be.restdto.policy.response.PolicyResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateSupportProgressDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateSupportTicketDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateTicketMessageDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportTicketResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportTicketDetailResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.TicketMessageResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportProgressResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.UpdateSupportTicketStatusDTO;
import apap.ti._5.Insurance_2306245466_be.security.jwt.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SupportTicketServiceImpl implements SupportTicketService {

    @Autowired
    private SupportTicketRepository supportTicketRepository;

    @Autowired
    private TicketMessageRepository ticketMessageRepository;

    @Autowired
    private SupportProgressRepository supportProgressRepository;

    @Autowired
    private ExternalApiService externalApiService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private HttpServletRequest request;

    @Autowired
    PolicyRepository policyRepository;

    @Autowired
    private PolicyRestService policyRestService;

    // Membuat tiket bantuan baru dengan validasi kepemilikan terhadap booking eksternal atau polis internal yang dilaporkan.
    @Override
    @Transactional
    public SupportTicketResponseDTO createTicket(CreateSupportTicketDTO dto) {
        if (!checkAuthorization("Customer")) {
            throw new SecurityException("Forbidden: Hanya Customer yang dapat membuat tiket.");
        }

        String token = request.getHeader("Authorization").substring(7);
        String userId = jwtUtils.getIdFromJwtToken(token);
        // AMBIL NAMA DARI TOKEN
        String userName = jwtUtils.getNameFromJwtToken(token);

        if(dto.getExternalServiceSource().equalsIgnoreCase("Insurance")) {
            if(policyRepository.findPolicyById(dto.getExternalBookingId()) == null){
                throw new IllegalArgumentException("Booking ID tidak valid atau tidak ditemukan di layanan " + dto.getExternalServiceSource());
            }
        } else {
            boolean isValidBooking = externalApiService.validateBookingId(
                    dto.getExternalBookingId(),
                    dto.getExternalServiceSource()
            );

            if (!isValidBooking) {
                throw new IllegalArgumentException("Booking ID tidak valid atau tidak ditemukan di layanan " + dto.getExternalServiceSource());
            }
        }

        SupportTicket ticket = SupportTicket.builder()
                .userId(userId)
                .subject(dto.getSubject())
                .status("Open")
                .externalServiceSource(dto.getExternalServiceSource())
                .externalBookingId(dto.getExternalBookingId())
                .build();

        SupportTicket savedTicket = supportTicketRepository.save(ticket);

        TicketMessage message = TicketMessage.builder()
                .supportTicket(savedTicket)
                .ticketId(savedTicket.getId())
                .senderId(userId)
                .senderName(userName) // SIMPAN NAMA PENGIRIM
                .messageBody(dto.getMessageBody())
                .build();
        ticketMessageRepository.save(message);

        SupportProgress progress = SupportProgress.builder()
                .supportTicket(savedTicket)
                .supportTicketId(savedTicket.getId())
                .text("Tiket dibuat oleh Customer.")
                .role("Customer")
                .userId(userId)
                .userName(userName) // SIMPAN NAMA USER
                .build();
        supportProgressRepository.save(progress);

        return convertToDTO(savedTicket);
    }

    // Menyediakan daftar opsi booking yang valid (dari internal atau eksternal) untuk dipilih user saat membuat tiket.
    @Override
    public List<Object> getBookingOptions(String serviceSource) {
        String token = request.getHeader("Authorization").substring(7);
        String currentUserId = jwtUtils.getIdFromJwtToken(token);

        if ("Insurance".equalsIgnoreCase(serviceSource)) {
            Sort sort = Sort.by("createdAt").descending();
            List<PolicyResponseDTO> policies = policyRestService.getAllPolicy(null);

            return new ArrayList<>(policies);
        } else {
            // Ambil dari External API melalui proxy service
            return (List<Object>) externalApiService.getCustomerBookings(serviceSource, currentUserId);
        }
    }

    // Mengambil daftar tiket bantuan dengan penerapan filter role (Admin lihat semua, Customer lihat milik sendiri, Vendor lihat layanan terkait).
    @Override
    public List<SupportTicketResponseDTO> getAllTickets(String userIdFilter, String statusFilter, String serviceSourceFilter) {
        String token = request.getHeader("Authorization").substring(7);
        String currentUserRole = jwtUtils.getRoleFromJwtToken(token);
        String currentUserId = jwtUtils.getIdFromJwtToken(token);

        Sort sort = Sort.by("createdAt").descending();
        List<SupportTicket> tickets;

        if ("Superadmin".equals(currentUserRole)) {
            tickets = supportTicketRepository.findAllByFilters(userIdFilter, statusFilter, serviceSourceFilter, sort);
        } else if ("Customer".equals(currentUserRole)) {
            tickets = supportTicketRepository.findByCustomer(currentUserId, statusFilter, serviceSourceFilter, sort);
        } else {
            String allowedSource = mapRoleToServiceSource(currentUserRole);
            if (allowedSource == null) return new ArrayList<>();

            tickets = supportTicketRepository.findByVendor(allowedSource, userIdFilter, statusFilter, sort);

            tickets = filterTicketsForVendor(tickets, currentUserRole, currentUserId);
        }

        return tickets.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Mengambil detail tiket, riwayat pesan, progress, serta informasi booking terkait dengan validasi hak akses pengguna.
    @Override
    public SupportTicketDetailResponseDTO getTicketDetail(UUID ticketId) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with ID: " + ticketId));

        String token = request.getHeader("Authorization").substring(7);
        String currentUserRole = jwtUtils.getRoleFromJwtToken(token);
        String currentUserId = jwtUtils.getIdFromJwtToken(token);

        validateTicketAccess(ticket, currentUserRole, currentUserId);

        Object bookingInfo = fetchBookingInfo(ticket.getExternalServiceSource(), ticket.getExternalBookingId());

        return convertToDetailDTO(ticket, bookingInfo);
    }

    // Menghapus tiket bantuan secara soft-delete, hanya diizinkan untuk tiket berstatus 'Open' dan oleh pemilik yang sah.
    @Override
    @Transactional
    public void deleteTicket(UUID ticketId) {
        String token = request.getHeader("Authorization").substring(7);
        String currentUserRole = jwtUtils.getRoleFromJwtToken(token);
        String currentUserId = jwtUtils.getIdFromJwtToken(token);

        if (!"Superadmin".equals(currentUserRole) && !"Customer".equals(currentUserRole)) {
            throw new SecurityException("Forbidden: Role Anda tidak memiliki izin untuk menghapus tiket.");
        }

        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with ID: " + ticketId));

        if (ticket.getDeletedAt() != null) {
            throw new IllegalArgumentException("Ticket not found (already deleted).");
        }

        if ("Customer".equals(currentUserRole) && !ticket.getUserId().equals(currentUserId)) {
            throw new SecurityException("Forbidden: Anda hanya dapat menghapus tiket milik Anda sendiri.");
        }

        if (!"Open".equalsIgnoreCase(ticket.getStatus())) {
            throw new IllegalStateException("Gagal menghapus: Hanya tiket dengan status 'Open' yang dapat dihapus.");
        }

        ticket.setDeletedAt(LocalDateTime.now());
        supportTicketRepository.save(ticket);
    }


    private void validateTicketAccess(SupportTicket ticket, String role, String userId) {
        if ("Superadmin".equals(role)) {
            return;
        }

        if ("Customer".equals(role)) {
            if (!ticket.getUserId().equals(userId)) {
                throw new SecurityException("Forbidden: Anda tidak memiliki akses ke tiket ini.");
            }
            return;
        }

        String expectedSource = mapRoleToServiceSource(role);
        if (expectedSource == null || !expectedSource.equalsIgnoreCase(ticket.getExternalServiceSource())) {
            throw new SecurityException("Forbidden: Role anda tidak sesuai dengan layanan tiket ini.");
        }

        boolean isOwner = false;

        switch (role) {
            case "AccomodationOwner":
                AccommodationDTO accBooking = externalApiService.getAccommodationBookingDetail(ticket.getExternalBookingId());
                if (accBooking != null) {
                    List<PropertyDTO> myProperties = externalApiService.getAllProperties();
                    isOwner = myProperties.stream()
                            .anyMatch(p -> p.getOwnerID().toString().equals(userId) &&
                                    p.getPropertyID().equals(accBooking.getPropertyID()));
                }
                break;

            case "FlightAirline":
                if(ticket.getExternalServiceSource().equalsIgnoreCase("Flight")){
                    isOwner = true;
                }
                break;

            case "RentalVendor":
                List<RentalBookingDTO> myRentals = externalApiService.getRentalBookingsForVendor();
                if (myRentals != null) {
                    isOwner = myRentals.stream()
                            .anyMatch(b -> b.getId().equals(ticket.getExternalBookingId()));
                }
                break;

            case "TourPackageVendor":
                List<TourPackageDTO> myPackages = externalApiService.getPackagesByVendor();
                if (myPackages != null) {
                    isOwner = myPackages.stream()
                            .anyMatch(p -> p.getId().equals(ticket.getExternalBookingId()));
                }
                break;

            case "InsuranceProvider":
                Policy policy = policyRepository.findPolicyById(ticket.getExternalBookingId());
                if (policy != null && policy.getOrderedPlans() != null) {
                    isOwner = policy.getOrderedPlans().stream()
                            .anyMatch(op -> op.getInsurancePlan().getProviderId().equals(userId));
                }
                break;
        }

        if (!isOwner) {
            throw new SecurityException("Forbidden: Tiket ini tidak terkait dengan layanan/aset Anda.");
        }
    }

    @Override
    @Transactional
    public SupportProgressResponseDTO addTicketProgress(UUID ticketId, CreateSupportProgressDTO dto) {
        String token = request.getHeader("Authorization").substring(7);
        String currentUserRole = jwtUtils.getRoleFromJwtToken(token);
        String currentUserId = jwtUtils.getIdFromJwtToken(token);
        String currentUserName = jwtUtils.getNameFromJwtToken(token);

        if ("Customer".equalsIgnoreCase(currentUserRole)) {
            throw new SecurityException("Forbidden: Customer tidak dapat menambahkan progress.");
        }

        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with ID: " + ticketId));

        validateTicketAccess(ticket, currentUserRole, currentUserId);

        if ("Closed".equalsIgnoreCase(ticket.getStatus())) {
            throw new IllegalStateException("Tidak dapat menambah progress pada tiket yang sudah Closed.");
        }

        SupportProgress progress = SupportProgress.builder()
                .supportTicket(ticket)
                .supportTicketId(ticket.getId())
                .text(dto.getText())
                .role(currentUserRole)
                .userId(currentUserId)
                .userName(currentUserName)
                .build();
        SupportProgress savedProgress = supportProgressRepository.save(progress);

        if ("Open".equalsIgnoreCase(ticket.getStatus())) {
            ticket.setStatus("In Progress");
            ticket.setUpdatedAt(LocalDateTime.now());
            supportTicketRepository.save(ticket);
        }

        return SupportProgressResponseDTO.builder()
                .id(savedProgress.getId())
                .text(savedProgress.getText())
                .role(savedProgress.getRole())
                .userId(savedProgress.getUserId())
                .userName(savedProgress.getUserName())
                .createdAt(savedProgress.getCreatedAt())
                .build();
    }

    // Menghapus entri progress tertentu dari riwayat tiket jika user memiliki hak akses yang sesuai.
    @Override
    @Transactional
    public void deleteTicketProgress(UUID ticketId, UUID progressId) {
        String token = request.getHeader("Authorization").substring(7);
        String currentUserRole = jwtUtils.getRoleFromJwtToken(token);
        String currentUserId = jwtUtils.getIdFromJwtToken(token);

        if ("Customer".equalsIgnoreCase(currentUserRole)) {
            throw new SecurityException("Forbidden: Customer tidak dapat menghapus progress.");
        }

        SupportProgress progress = supportProgressRepository.findById(progressId)
                .orElseThrow(() -> new IllegalArgumentException("Progress not found with ID: " + progressId));

        if (!progress.getSupportTicketId().equals(ticketId)) {
            throw new IllegalArgumentException("Progress ini tidak milik tiket dengan ID tersebut.");
        }

        if (!progress.getUserId().equals(currentUserId)) {
            throw new SecurityException("Forbidden: Anda hanya dapat menghapus progress yang Anda buat sendiri.");
        }

        progress.setDeletedAt(LocalDateTime.now());
        supportProgressRepository.save(progress);
    }

    // Menambahkan pesan balasan baru dari user atau admin ke dalam percakapan tiket.
    @Override
    @Transactional
    public TicketMessageResponseDTO addTicketMessage(UUID ticketId, CreateTicketMessageDTO dto) {
        String token = request.getHeader("Authorization").substring(7);
        String currentUserId = jwtUtils.getIdFromJwtToken(token);
        // AMBIL NAMA DARI TOKEN
        String currentUserName = jwtUtils.getNameFromJwtToken(token);

        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with ID: " + ticketId));

        validateTicketAccess(ticket, jwtUtils.getRoleFromJwtToken(token), currentUserId);

        TicketMessage message = TicketMessage.builder()
                .supportTicket(ticket)
                .ticketId(ticket.getId())
                .senderId(currentUserId)
                .senderName(currentUserName) // SIMPAN NAMA
                .messageBody(dto.getMessageBody())
                .build();

        TicketMessage savedMessage = ticketMessageRepository.save(message);

        ticket.setUpdatedAt(LocalDateTime.now());
        supportTicketRepository.save(ticket);

        return TicketMessageResponseDTO.builder()
                .id(savedMessage.getId())
                .senderId(savedMessage.getSenderId())
                .senderName(savedMessage.getSenderName()) // RETURN NAMA
                .messageBody(savedMessage.getMessageBody())
                .createdAt(savedMessage.getCreatedAt())
                .build();
    }

    // Mengambil seluruh riwayat pesan percakapan yang terdapat dalam sebuah tiket bantuan.
    @Override
    @Transactional(readOnly = true)
    public List<TicketMessageResponseDTO> getTicketMessages(UUID ticketId) {
        String token = request.getHeader("Authorization").substring(7);
        String currentUserRole = jwtUtils.getRoleFromJwtToken(token);
        String currentUserId = jwtUtils.getIdFromJwtToken(token);

        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with ID: " + ticketId));

        validateTicketAccess(ticket, currentUserRole, currentUserId);

        return ticket.getMessages().stream()
                .map(msg -> TicketMessageResponseDTO.builder()
                        .id(msg.getId())
                        .senderId(msg.getSenderId())
                        .messageBody(msg.getMessageBody())
                        .createdAt(msg.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }


    private List<SupportTicket> filterTicketsForVendor(List<SupportTicket> tickets, String role, String userId) {
        if ("RentalVendor".equals(role)) {
            List<RentalBookingDTO> myBookings = externalApiService.getRentalBookingsForVendor();
            Set<String> ids = (myBookings == null) ? new HashSet<>() :
                    myBookings.stream().map(RentalBookingDTO::getId).collect(Collectors.toSet());
            return tickets.stream().filter(t -> ids.contains(t.getExternalBookingId())).collect(Collectors.toList());

        } else if ("TourPackageVendor".equals(role)) {
            List<TourPackageDTO> myPkgs = externalApiService.getPackagesByVendor();
            Set<String> ids = (myPkgs == null) ? new HashSet<>() :
                    myPkgs.stream().map(TourPackageDTO::getId).collect(Collectors.toSet());
            return tickets.stream().filter(t -> ids.contains(t.getExternalBookingId())).collect(Collectors.toList());

        } else if ("InsuranceProvider".equals(role)) {
            Set<String> ids = policyRepository.findAll().stream()
                    .filter(p -> p.getOrderedPlans().stream().anyMatch(op -> op.getInsurancePlan().getProviderId().equals(userId)))
                    .map(Policy::getId).collect(Collectors.toSet());
            return tickets.stream().filter(t -> ids.contains(t.getExternalBookingId())).collect(Collectors.toList());

        } else if ("AccomodationOwner".equals(role)) {
            List<AccommodationDTO> books = externalApiService.getAllAccommodationBookings();
            Set<String> ids = books.stream().map(AccommodationDTO::getBookingID).collect(Collectors.toSet());
            return tickets.stream().filter(t -> ids.contains(t.getExternalBookingId())).collect(Collectors.toList());

        } else if ("FlightAirline".equals(role)) {
            tickets = supportTicketRepository.findByExternalServiceSourceAndDeletedAtIsNull("Flight");
        }

        return tickets;
    }

    private Object fetchBookingInfo(String source, String bookingId) {
        Object bookingInfo = null;
        try {
            if ("Accommodation".equalsIgnoreCase(source)) {
                bookingInfo = externalApiService.getAccommodationBookingDetail(bookingId);
            } else if ("Flight".equalsIgnoreCase(source)) {
                bookingInfo = externalApiService.getFlightBookingDetail(bookingId);
            } else if ("Rentals".equalsIgnoreCase(source) || "Vehicle Rental".equalsIgnoreCase(source)) {
                bookingInfo = externalApiService.getRentalBookingDetail(bookingId);
            } else if ("Package".equalsIgnoreCase(source) || "Tour Package".equalsIgnoreCase(source)) {
                bookingInfo = externalApiService.getTourPackageDetail(bookingId);
            } else if ("Insurance".equalsIgnoreCase(source)) {
                bookingInfo = policyRestService.getPolicyById(bookingId);
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch booking detail: " + e.getMessage());
        }
        if (bookingInfo == null) {
            return "Data booking tidak ditemukan di layanan " + source + " atau ID tidak valid.";
        }
        return bookingInfo;
    }

    // Mengubah status tiket (misal: Open -> In Progress -> Closed) dengan validasi alur status.
    @Override
    @Transactional
    public SupportTicketResponseDTO updateTicketStatus(UUID ticketId, UpdateSupportTicketStatusDTO dto) {
        String token = request.getHeader("Authorization").substring(7);
        String currentUserRole = jwtUtils.getRoleFromJwtToken(token);
        String currentUserId = jwtUtils.getIdFromJwtToken(token);
        String currentUserName = jwtUtils.getNameFromJwtToken(token);

        if ("Customer".equalsIgnoreCase(currentUserRole)) {
            throw new SecurityException("Forbidden: Customer tidak dapat mengubah status tiket.");
        }

        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with ID: " + ticketId));

        validateTicketAccess(ticket, currentUserRole, currentUserId);

        String currentStatus = ticket.getStatus();
        String newStatus = dto.getStatus();

        if ("Closed".equalsIgnoreCase(currentStatus)) {
            throw new IllegalStateException("Gagal: Tiket yang sudah 'Closed' bersifat final dan tidak dapat diubah.");
        }

        if ("Open".equalsIgnoreCase(currentStatus)) {
            if (!"In Progress".equalsIgnoreCase(newStatus)) {
                throw new IllegalStateException("Gagal: Tiket 'Open' harus diubah menjadi 'In Progress' terlebih dahulu sebelum 'Closed'.");
            }
        } else if ("In Progress".equalsIgnoreCase(currentStatus)) {
            if (!"Closed".equalsIgnoreCase(newStatus)) {
                throw new IllegalStateException("Gagal: Tiket 'In Progress' hanya dapat diubah menjadi 'Closed'. Tidak bisa kembali ke 'Open'.");
            }
        }

        ticket.setStatus(newStatus);
        ticket.setUpdatedAt(LocalDateTime.now());

        SupportProgress progress = SupportProgress.builder()
                .supportTicket(ticket)
                .supportTicketId(ticket.getId())
                .text(String.format("Status diubah dari '%s' menjadi '%s'.", currentStatus, newStatus))
                .role(currentUserRole)
                .userId(currentUserId)
                .userName(currentUserName)
                .build();

        supportProgressRepository.save(progress);
        SupportTicket updatedTicket = supportTicketRepository.save(ticket);

        return convertToDTO(updatedTicket);
    }

    private SupportTicketDetailResponseDTO convertToDetailDTO(SupportTicket ticket, Object bookingInfo) {
        List<TicketMessageResponseDTO> messageDTOs = ticket.getMessages().stream()
                .map(msg -> TicketMessageResponseDTO.builder()
                        .id(msg.getId())
                        .senderId(msg.getSenderId())
                        .senderName(msg.getSenderName() != null ? msg.getSenderName() : msg.getSenderId()) // Use DB value
                        .messageBody(msg.getMessageBody())
                        .createdAt(msg.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        List<SupportProgressResponseDTO> progressDTOs = ticket.getProgressHistory().stream()
                .map(prog -> SupportProgressResponseDTO.builder()
                        .id(prog.getId())
                        .text(prog.getText())
                        .role(prog.getRole())
                        .userId(prog.getUserId())
                        .userName(prog.getUserName() != null ? prog.getUserName() : prog.getUserId()) // Use DB value
                        .createdAt(prog.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return SupportTicketDetailResponseDTO.builder()
                .id(ticket.getId())
                .userId(ticket.getUserId())
                .subject(ticket.getSubject())
                .status(ticket.getStatus())
                .externalServiceSource(ticket.getExternalServiceSource())
                .externalBookingId(ticket.getExternalBookingId())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .messages(messageDTOs)
                .progressHistory(progressDTOs)
                .bookingInfo(bookingInfo)
                .build();
    }

    private SupportTicketResponseDTO convertToDTO(SupportTicket ticket) {
        return SupportTicketResponseDTO.builder()
                .id(ticket.getId().toString())
                .userId(ticket.getUserId())
                .subject(ticket.getSubject())
                .status(ticket.getStatus())
                .externalServiceSource(ticket.getExternalServiceSource())
                .externalBookingId(ticket.getExternalBookingId())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .build();
    }

    private boolean checkAuthorization(String role) {
        String headerAuth = request.getHeader("Authorization");
        String token;
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            token = headerAuth.substring(7);
        } else {
            token = null;
        }
        if (token == null) {
            throw new SecurityException("Unauthorized: Missing token");
        }
        String currentUserRole = jwtUtils.getRoleFromJwtToken(token);
        return role.equalsIgnoreCase(currentUserRole);
    }

    private String mapRoleToServiceSource(String role) {
        return switch (role) {
            case "AccomodationOwner" -> "Accommodation";
            case "FlightAirline" -> "Flight";
            case "RentalVendor" -> "Rentals";
            case "TourPackageVendor" -> "Package";
            case "InsuranceProvider" -> "Insurance";
            default -> null;
        };
    }
}