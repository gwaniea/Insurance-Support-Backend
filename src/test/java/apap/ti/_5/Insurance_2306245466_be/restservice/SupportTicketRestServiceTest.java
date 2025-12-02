package apap.ti._5.Insurance_2306245466_be.restservice;

import apap.ti._5.Insurance_2306245466_be.model.*;
import apap.ti._5.Insurance_2306245466_be.repository.*;
import apap.ti._5.Insurance_2306245466_be.restdto.external.*;
import apap.ti._5.Insurance_2306245466_be.restdto.policy.response.PolicyResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateSupportProgressDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateSupportTicketDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.CreateTicketMessageDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.request.UpdateSupportTicketStatusDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportProgressResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportTicketDetailResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.SupportTicketResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.support.response.TicketMessageResponseDTO;
import apap.ti._5.Insurance_2306245466_be.security.jwt.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SupportTicketRestServiceTest {

    @Mock
    private SupportTicketRepository supportTicketRepository;

    @Mock
    private TicketMessageRepository ticketMessageRepository;

    @Mock
    private SupportProgressRepository supportProgressRepository;

    @Mock
    private ExternalApiService externalApiService;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private HttpServletRequest request;

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private PolicyRestService policyRestService;

    @InjectMocks
    private SupportTicketServiceImpl supportTicketService;

    private SupportTicket supportTicket;
    private CreateSupportTicketDTO createTicketDTO;
    private Policy policy;

    @BeforeEach
    void setUp() {
        supportTicket = SupportTicket.builder()
                .id(UUID.randomUUID())
                .userId("USER-1")
                .subject("Issue with Booking")
                .status("Open")
                .externalServiceSource("Insurance")
                .externalBookingId("POL1")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .messages(new ArrayList<>())
                .progressHistory(new ArrayList<>())
                .build();

        createTicketDTO = new CreateSupportTicketDTO();
        createTicketDTO.setSubject("Issue with Booking");
        createTicketDTO.setExternalServiceSource("Insurance");
        createTicketDTO.setExternalBookingId("POL1");
        createTicketDTO.setMessageBody("Help me");

        policy = Policy.builder()
                .id("POL1")
                .userId("USER-1")
                .build();
    }

    // ========================== CREATE TICKET ==========================

    @Test
    void testCreateTicket_Success_Insurance() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");
        when(jwtUtils.getNameFromJwtToken("valid-token")).thenReturn("User One");

        when(policyRepository.findPolicyById("POL1")).thenReturn(policy);
        when(supportTicketRepository.save(any(SupportTicket.class))).thenReturn(supportTicket);
        when(ticketMessageRepository.save(any(TicketMessage.class))).thenReturn(new TicketMessage());
        when(supportProgressRepository.save(any(SupportProgress.class))).thenReturn(new SupportProgress());

        SupportTicketResponseDTO result = supportTicketService.createTicket(createTicketDTO);

        assertNotNull(result);
        assertEquals("Open", result.getStatus());
        verify(supportTicketRepository, times(1)).save(any(SupportTicket.class));
    }

    @Test
    void testCreateTicket_Success_External() {
        createTicketDTO.setExternalServiceSource("Flight");
        createTicketDTO.setExternalBookingId("FLIGHT-123");
        supportTicket.setExternalServiceSource("Flight");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");
        when(jwtUtils.getNameFromJwtToken("valid-token")).thenReturn("User One");

        when(externalApiService.validateBookingId("FLIGHT-123", "Flight")).thenReturn(true);
        when(supportTicketRepository.save(any(SupportTicket.class))).thenReturn(supportTicket);

        SupportTicketResponseDTO result = supportTicketService.createTicket(createTicketDTO);

        assertNotNull(result);
        assertEquals("Flight", result.getExternalServiceSource());
    }

    @Test
    void testCreateTicket_InvalidBooking_Insurance() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(policyRepository.findPolicyById("POL1")).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> {
            supportTicketService.createTicket(createTicketDTO);
        });
    }

    @Test
    void testCreateTicket_InvalidBooking_External() {
        createTicketDTO.setExternalServiceSource("Flight");
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(externalApiService.validateBookingId(anyString(), anyString())).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            supportTicketService.createTicket(createTicketDTO);
        });
    }

    @Test
    void testCreateTicket_Unauthorized() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin"); // Only Customer can create

        assertThrows(SecurityException.class, () -> {
            supportTicketService.createTicket(createTicketDTO);
        });
    }

    // ========================== GET BOOKING OPTIONS ==========================

    @Test
    void testGetBookingOptions_Insurance() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        List<PolicyResponseDTO> policies = Collections.singletonList(new PolicyResponseDTO());
        when(policyRestService.getAllPolicy(null)).thenReturn(policies);

        List<Object> result = supportTicketService.getBookingOptions("Insurance");
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetBookingOptions_External() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        List<Object> bookings = Collections.singletonList("FlightBooking1");
        doReturn(bookings).when(externalApiService).getCustomerBookings("Flight", "USER-1");

        List<Object> result = supportTicketService.getBookingOptions("Flight");
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ========================== GET ALL TICKETS (Including Vendor Filters) ==========================

    @Test
    void testGetAllTickets_Superadmin() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        when(supportTicketRepository.findAllByFilters(any(), any(), any(), any(Sort.class)))
                .thenReturn(Collections.singletonList(supportTicket));

        List<SupportTicketResponseDTO> result = supportTicketService.getAllTickets(null, null, null);
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllTickets_Customer() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findByCustomer(eq("USER-1"), any(), any(), any(Sort.class)))
                .thenReturn(Collections.singletonList(supportTicket));

        List<SupportTicketResponseDTO> result = supportTicketService.getAllTickets(null, null, null);
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllTickets_Vendor_Rental_Filtering() {
        SupportTicket t1 = SupportTicket.builder().id(UUID.randomUUID()).externalServiceSource("Rentals").externalBookingId("R-1").build();
        SupportTicket t2 = SupportTicket.builder().id(UUID.randomUUID()).externalServiceSource("Rentals").externalBookingId("R-2").build(); // Not mine

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("RentalVendor");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("VENDOR-1");

        when(supportTicketRepository.findByVendor(eq("Rentals"), any(), any(), any(Sort.class)))
                .thenReturn(Arrays.asList(t1, t2));

        RentalBookingDTO rb1 = RentalBookingDTO.builder().id("R-1").build();
        when(externalApiService.getRentalBookingsForVendor()).thenReturn(Collections.singletonList(rb1));

        List<SupportTicketResponseDTO> result = supportTicketService.getAllTickets(null, null, null);
        assertEquals(1, result.size());
        assertEquals("R-1", result.get(0).getExternalBookingId());
    }

    @Test
    void testGetAllTickets_Vendor_Package_Filtering() {
        SupportTicket t1 = SupportTicket.builder().id(UUID.randomUUID()).externalServiceSource("Package").externalBookingId("P-1").build();
        SupportTicket t2 = SupportTicket.builder().id(UUID.randomUUID()).externalServiceSource("Package").externalBookingId("P-2").build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("TourPackageVendor");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("VENDOR-1");

        when(supportTicketRepository.findByVendor(eq("Package"), any(), any(), any(Sort.class)))
                .thenReturn(Arrays.asList(t1, t2));

        TourPackageDTO tp1 = TourPackageDTO.builder().id("P-1").build();
        when(externalApiService.getPackagesByVendor()).thenReturn(Collections.singletonList(tp1));

        List<SupportTicketResponseDTO> result = supportTicketService.getAllTickets(null, null, null);
        assertEquals(1, result.size());
        assertEquals("P-1", result.get(0).getExternalBookingId());
    }

    @Test
    void testGetAllTickets_Vendor_Accommodation_Filtering() {
        SupportTicket t1 = SupportTicket.builder().id(UUID.randomUUID()).externalServiceSource("Accommodation").externalBookingId("A-1").build();
        SupportTicket t2 = SupportTicket.builder().id(UUID.randomUUID()).externalServiceSource("Accommodation").externalBookingId("A-2").build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("AccomodationOwner");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("OWNER-1");

        when(supportTicketRepository.findByVendor(eq("Accommodation"), any(), any(), any(Sort.class)))
                .thenReturn(Arrays.asList(t1, t2));

        AccommodationDTO acc1 = AccommodationDTO.builder().bookingID("A-1").build();
        when(externalApiService.getAllAccommodationBookings()).thenReturn(Collections.singletonList(acc1));

        List<SupportTicketResponseDTO> result = supportTicketService.getAllTickets(null, null, null);
        assertEquals(1, result.size());
        assertEquals("A-1", result.get(0).getExternalBookingId());
    }

    @Test
    void testGetAllTickets_Vendor_Flight_Filtering() {
        SupportTicket t1 = SupportTicket.builder().id(UUID.randomUUID()).externalServiceSource("Flight").externalBookingId("B-1").build();
        SupportTicket t2 = SupportTicket.builder().id(UUID.randomUUID()).externalServiceSource("Flight").externalBookingId("B-2").build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("FlightAirline");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("AIRLINE-1");

        when(supportTicketRepository.findByVendor(eq("Flight"), any(), any(), any(Sort.class)))
                .thenReturn(Arrays.asList(t1, t2));

        // PERUBAHAN: Service sekarang query langsung dari repository
        when(supportTicketRepository.findByExternalServiceSourceAndDeletedAtIsNull("Flight"))
                .thenReturn(Arrays.asList(t1, t2));

        List<SupportTicketResponseDTO> result = supportTicketService.getAllTickets(null, null, null);

        // Sekarang semua Flight ticket dikembalikan (tidak ada filtering lagi)
        assertEquals(2, result.size());
    }

    @Test
    void testGetAllTickets_Vendor_InvalidRole() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("UnknownRole");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        List<SupportTicketResponseDTO> result = supportTicketService.getAllTickets(null, null, null);
        assertTrue(result.isEmpty());
    }

    // ========================== VALIDATE TICKET ACCESS (via getTicketDetail) ==========================

    @Test
    void testGetTicketDetail_Success_Owner() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(policyRestService.getPolicyById("POL1")).thenReturn(new PolicyResponseDTO());

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertNotNull(result);
    }

    @Test
    void testGetTicketDetail_Forbidden_WrongCustomer() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-2"); // Different user

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        assertThrows(SecurityException.class, () -> {
            supportTicketService.getTicketDetail(supportTicket.getId());
        });
    }

    @Test
    void testGetTicketDetail_Vendor_WrongService() {
        // RentalVendor trying to access Insurance Ticket
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("RentalVendor");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        assertThrows(SecurityException.class, () -> {
            supportTicketService.getTicketDetail(supportTicket.getId());
        });
    }

    @Test
    void testGetTicketDetail_Vendor_Accommodation_Success() {
        supportTicket.setExternalServiceSource("Accommodation");
        supportTicket.setExternalBookingId("ACC-1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("AccomodationOwner");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("OWNER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        // Mock Validate Access
        AccommodationDTO accBooking = AccommodationDTO.builder().propertyID("PROP-1").build();
        when(externalApiService.getAccommodationBookingDetail("ACC-1")).thenReturn(accBooking);

        PropertyDTO prop = PropertyDTO.builder().propertyID("PROP-1").ownerID(UUID.fromString("00000000-0000-0000-0000-000000000001")).build(); // Mock UUID match
        // Assuming OWNER-1 matches this UUID string representation logic or logic in service is string based
        // Service logic: p.getOwnerID().toString().equals(userId)
        // Let's use a matching UUID
        UUID ownerUuid = UUID.fromString("00000000-0000-0000-0000-000000000001");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn(ownerUuid.toString());

        when(externalApiService.getAllProperties()).thenReturn(Collections.singletonList(prop));

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertNotNull(result);
    }

    @Test
    void testGetTicketDetail_Vendor_Accommodation_Forbidden() {
        supportTicket.setExternalServiceSource("Accommodation");
        supportTicket.setExternalBookingId("ACC-1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("AccomodationOwner");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("OWNER-2");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(externalApiService.getAccommodationBookingDetail("ACC-1")).thenReturn(new AccommodationDTO());
        when(externalApiService.getAllProperties()).thenReturn(Collections.emptyList());

        assertThrows(SecurityException.class, () -> {
            supportTicketService.getTicketDetail(supportTicket.getId());
        });
    }

    @Test
    void testGetTicketDetail_Vendor_Rental_Success() {
        supportTicket.setExternalServiceSource("Rentals");
        supportTicket.setExternalBookingId("RENT-1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("RentalVendor");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("VENDOR-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        // Mock Validate Access
        RentalBookingDTO rentalBooking = RentalBookingDTO.builder().id("RENT-1").build();
        when(externalApiService.getRentalBookingsForVendor()).thenReturn(Collections.singletonList(rentalBooking));

        // Mock Fetch Info
        when(externalApiService.getRentalBookingDetail("RENT-1")).thenReturn(rentalBooking);

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertNotNull(result);
    }

    @Test
    void testGetTicketDetail_Vendor_Rental_Forbidden() {
        supportTicket.setExternalServiceSource("Rentals");
        supportTicket.setExternalBookingId("RENT-1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("RentalVendor");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(externalApiService.getRentalBookingsForVendor()).thenReturn(Collections.emptyList());

        assertThrows(SecurityException.class, () -> {
            supportTicketService.getTicketDetail(supportTicket.getId());
        });
    }

    @Test
    void testGetTicketDetail_Vendor_Package_Success() {
        supportTicket.setExternalServiceSource("Package");
        supportTicket.setExternalBookingId("PKG-1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("TourPackageVendor");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        // Mock Validate Access
        TourPackageDTO pkg = TourPackageDTO.builder().id("PKG-1").build();
        when(externalApiService.getPackagesByVendor()).thenReturn(Collections.singletonList(pkg));

        // Mock Fetch Info
        when(externalApiService.getTourPackageDetail("PKG-1")).thenReturn(pkg);

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertNotNull(result);
    }

    // ========================== FETCH BOOKING INFO (via getTicketDetail) ==========================

    @Test
    void testGetTicketDetail_BookingInfo_Null() {
        // Testing exception handling / null return in fetchBookingInfo
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        // Mock getPolicyById returning null -> fetchBookingInfo returns string message
        when(policyRestService.getPolicyById("POL1")).thenReturn(null);

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertTrue(result.getBookingInfo() instanceof String);
        assertTrue(result.getBookingInfo().toString().contains("Data booking tidak ditemukan"));
    }

    @Test
    void testGetTicketDetail_BookingInfo_Exception() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        // Mock exception
        when(policyRestService.getPolicyById("POL1")).thenThrow(new RuntimeException("API Down"));

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertTrue(result.getBookingInfo() instanceof String);
    }

    @Test
    void testFetchBookingInfo_Flight() {
        supportTicket.setExternalServiceSource("Flight");
        supportTicket.setExternalBookingId("FLIGHT-1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(externalApiService.getFlightBookingDetail("FLIGHT-1")).thenReturn(new FlightBookingDTO());

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertNotNull(result.getBookingInfo());
    }

    // ========================== UPDATE TICKET STATUS ==========================

    @Test
    void testUpdateTicketStatus_OpenToInProgress_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("ADMIN-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(supportTicketRepository.save(any(SupportTicket.class))).thenReturn(supportTicket);

        UpdateSupportTicketStatusDTO dto = new UpdateSupportTicketStatusDTO("In Progress");
        SupportTicketResponseDTO result = supportTicketService.updateTicketStatus(supportTicket.getId(), dto);

        assertNotNull(result);
        assertEquals("In Progress", supportTicket.getStatus());
    }

    @Test
    void testUpdateTicketStatus_InvalidTransition_OpenToClosed() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("ADMIN-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        UpdateSupportTicketStatusDTO dto = new UpdateSupportTicketStatusDTO("Closed");

        assertThrows(IllegalStateException.class, () -> {
            supportTicketService.updateTicketStatus(supportTicket.getId(), dto);
        });
    }

    @Test
    void testUpdateTicketStatus_Forbidden_Customer() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");

        UpdateSupportTicketStatusDTO dto = new UpdateSupportTicketStatusDTO("In Progress");
        assertThrows(SecurityException.class, () -> {
            supportTicketService.updateTicketStatus(supportTicket.getId(), dto);
        });
    }

    // ========================== DELETE TICKET ==========================

    @Test
    void testDeleteTicket_Success_Customer() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        supportTicketService.deleteTicket(supportTicket.getId());
        assertNotNull(supportTicket.getDeletedAt());
        verify(supportTicketRepository).save(supportTicket);
    }

    @Test
    void testDeleteTicket_Fail_NotOpen() {
        supportTicket.setStatus("In Progress");
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        assertThrows(IllegalStateException.class, () -> {
            supportTicketService.deleteTicket(supportTicket.getId());
        });
    }

    @Test
    void testDeleteTicket_Fail_AlreadyDeleted() {
        supportTicket.setDeletedAt(LocalDateTime.now());
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        assertThrows(IllegalArgumentException.class, () -> {
            supportTicketService.deleteTicket(supportTicket.getId());
        });
    }

    // ========================== ADD PROGRESS ==========================

    @Test
    void testAddTicketProgress_Success_AutoUpdateStatus() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("ADMIN-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(supportProgressRepository.save(any(SupportProgress.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateSupportProgressDTO dto = new CreateSupportProgressDTO("Working on it");
        SupportProgressResponseDTO result = supportTicketService.addTicketProgress(supportTicket.getId(), dto);

        assertNotNull(result);
        assertEquals("In Progress", supportTicket.getStatus());
    }

    @Test
    void testAddTicketProgress_Forbidden_Customer() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");

        CreateSupportProgressDTO dto = new CreateSupportProgressDTO("Info");
        assertThrows(SecurityException.class, () -> {
            supportTicketService.addTicketProgress(supportTicket.getId(), dto);
        });
    }

    @Test
    void testAddTicketProgress_Fail_Closed() {
        supportTicket.setStatus("Closed");
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("ADMIN-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        CreateSupportProgressDTO dto = new CreateSupportProgressDTO("Info");
        assertThrows(IllegalStateException.class, () -> {
            supportTicketService.addTicketProgress(supportTicket.getId(), dto);
        });
    }

    // ========================== ADD MESSAGE ==========================

    @Test
    void testAddTicketMessage_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(ticketMessageRepository.save(any(TicketMessage.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateTicketMessageDTO dto = new CreateTicketMessageDTO("Reply");
        TicketMessageResponseDTO result = supportTicketService.addTicketMessage(supportTicket.getId(), dto);

        assertNotNull(result);
        assertEquals("Reply", result.getMessageBody());
    }

    // ========================== DELETE PROGRESS ==========================

    @Test
    void testDeleteTicketProgress_Success() {
        UUID progressId = UUID.randomUUID();
        SupportProgress progress = SupportProgress.builder()
                .id(progressId)
                .supportTicketId(supportTicket.getId())
                .userId("ADMIN-1")
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("ADMIN-1");

        when(supportProgressRepository.findById(progressId)).thenReturn(Optional.of(progress));

        supportTicketService.deleteTicketProgress(supportTicket.getId(), progressId);
        assertNotNull(progress.getDeletedAt());
    }

    @Test
    void testDeleteTicketProgress_Forbidden_NotOwner() {
        UUID progressId = UUID.randomUUID();
        SupportProgress progress = SupportProgress.builder()
                .id(progressId)
                .supportTicketId(supportTicket.getId())
                .userId("ADMIN-2") // Different user
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("ADMIN-1");

        when(supportProgressRepository.findById(progressId)).thenReturn(Optional.of(progress));

        assertThrows(SecurityException.class, () -> {
            supportTicketService.deleteTicketProgress(supportTicket.getId(), progressId);
        });
    }

    @Test
    void testGetTicketMessages_Success() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        List<TicketMessageResponseDTO> result = supportTicketService.getTicketMessages(supportTicket.getId());
        assertNotNull(result);
    }

    @Test
    void testCheckAuthorization_MissingToken() {
        when(request.getHeader("Authorization")).thenReturn(null);

        assertThrows(SecurityException.class, () -> {
            supportTicketService.createTicket(createTicketDTO);
        });
    }

    @Test
    void testGetTicketDetail_Vendor_InsuranceProvider_Success() {
        supportTicket.setExternalServiceSource("Insurance");
        supportTicket.setExternalBookingId("POL1");

        InsurancePlan insurancePlan = InsurancePlan.builder()
                .id("IP-1")
                .providerId("PROVIDER-1")
                .build();

        OrderedPlan orderedPlan = OrderedPlan.builder()
                .id("OP-1")
                .insurancePlan(insurancePlan)
                .build();

        policy.setOrderedPlans(Arrays.asList(orderedPlan));

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("PROVIDER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(policyRepository.findPolicyById("POL1")).thenReturn(policy);
        when(policyRestService.getPolicyById("POL1")).thenReturn(new PolicyResponseDTO());

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertNotNull(result);
    }

    @Test
    void testGetTicketDetail_Vendor_InsuranceProvider_Forbidden() {
        supportTicket.setExternalServiceSource("Insurance");
        supportTicket.setExternalBookingId("POL1");

        InsurancePlan insurancePlan = InsurancePlan.builder()
                .id("IP-1")
                .providerId("PROVIDER-2") // Different provider
                .build();

        OrderedPlan orderedPlan = OrderedPlan.builder()
                .id("OP-1")
                .insurancePlan(insurancePlan)
                .build();

        policy.setOrderedPlans(Arrays.asList(orderedPlan));

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("PROVIDER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(policyRepository.findPolicyById("POL1")).thenReturn(policy);

        assertThrows(SecurityException.class, () -> {
            supportTicketService.getTicketDetail(supportTicket.getId());
        });
    }

    @Test
    void testGetTicketDetail_Vendor_InsuranceProvider_NullPolicy() {
        supportTicket.setExternalServiceSource("Insurance");
        supportTicket.setExternalBookingId("POL1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("PROVIDER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(policyRepository.findPolicyById("POL1")).thenReturn(null);

        assertThrows(SecurityException.class, () -> {
            supportTicketService.getTicketDetail(supportTicket.getId());
        });
    }

    // ========================== VALIDATE TICKET ACCESS - FLIGHT AIRLINE NULL FLIGHTS ==========================

    @Test
    void testGetTicketDetail_Vendor_FlightAirline_NullFlights() {
        supportTicket.setExternalServiceSource("Flight");
        supportTicket.setExternalBookingId("FLIGHT-1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("FlightAirline");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("AIRLINE-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(externalApiService.getFlightBookingDetail("FLIGHT-1")).thenReturn(new FlightBookingDTO());

        // PERUBAHAN: Sekarang FlightAirline langsung return true tanpa check flights
        // Tidak perlu mock getAllFlight lagi

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());

        // SEHARUSNYA SUCCESS, bukan throw exception
        assertNotNull(result);
    }


    @Test
    void testGetTicketDetail_Vendor_FlightAirline_NullBooking() {
        supportTicket.setExternalServiceSource("Flight");
        supportTicket.setExternalBookingId("FLIGHT-1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("FlightAirline");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("AIRLINE-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(externalApiService.getFlightBookingDetail("FLIGHT-1")).thenReturn(null);

        // PERUBAHAN: FlightAirline sekarang langsung allowed tanpa cek booking detail
        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());

        // SEHARUSNYA SUCCESS
        assertNotNull(result);
    }

    @Test
    void testGetTicketDetail_Vendor_FlightAirline_Success() {
        supportTicket.setExternalServiceSource("Flight");
        supportTicket.setExternalBookingId("FLIGHT-1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("FlightAirline");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("AIRLINE-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(externalApiService.getFlightBookingDetail("FLIGHT-1")).thenReturn(new FlightBookingDTO());

        // PERUBAHAN: Tidak perlu mock getAllFlight karena tidak dipakai lagi

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertNotNull(result);
    }

    // ========================== FILTER TICKETS FOR VENDOR - INSURANCE PROVIDER ==========================

    @Test
    void testGetAllTickets_Vendor_InsuranceProvider_Filtering() {
        SupportTicket t1 = SupportTicket.builder()
                .id(UUID.randomUUID())
                .externalServiceSource("Insurance")
                .externalBookingId("POL1")
                .build();

        SupportTicket t2 = SupportTicket.builder()
                .id(UUID.randomUUID())
                .externalServiceSource("Insurance")
                .externalBookingId("POL2")
                .build();

        InsurancePlan plan1 = InsurancePlan.builder()
                .id("IP-1")
                .providerId("PROVIDER-1")
                .build();

        OrderedPlan orderedPlan1 = OrderedPlan.builder()
                .id("OP-1")
                .insurancePlan(plan1)
                .build();

        Policy policy1 = Policy.builder()
                .id("POL1")
                .orderedPlans(Arrays.asList(orderedPlan1))
                .build();

        Policy policy2 = Policy.builder()
                .id("POL2")
                .orderedPlans(Collections.emptyList())
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("InsuranceProvider");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("PROVIDER-1");

        when(supportTicketRepository.findByVendor(eq("Insurance"), any(), any(), any(Sort.class)))
                .thenReturn(Arrays.asList(t1, t2));

        when(policyRepository.findAll()).thenReturn(Arrays.asList(policy1, policy2));

        List<SupportTicketResponseDTO> result = supportTicketService.getAllTickets(null, null, null);

        assertEquals(1, result.size());
        assertEquals("POL1", result.get(0).getExternalBookingId());
    }

    // ========================== FILTER TICKETS - NULL HANDLING ==========================

    @Test
    void testGetAllTickets_Vendor_Rental_NullBookings() {
        SupportTicket t1 = SupportTicket.builder()
                .id(UUID.randomUUID())
                .externalServiceSource("Rentals")
                .externalBookingId("R-1")
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("RentalVendor");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("VENDOR-1");

        when(supportTicketRepository.findByVendor(eq("Rentals"), any(), any(), any(Sort.class)))
                .thenReturn(Arrays.asList(t1));

        when(externalApiService.getRentalBookingsForVendor()).thenReturn(null); // NULL

        List<SupportTicketResponseDTO> result = supportTicketService.getAllTickets(null, null, null);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllTickets_Vendor_Package_NullPackages() {
        SupportTicket t1 = SupportTicket.builder()
                .id(UUID.randomUUID())
                .externalServiceSource("Package")
                .externalBookingId("P-1")
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("TourPackageVendor");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("VENDOR-1");

        when(supportTicketRepository.findByVendor(eq("Package"), any(), any(), any(Sort.class)))
                .thenReturn(Arrays.asList(t1));

        when(externalApiService.getPackagesByVendor()).thenReturn(null); // NULL

        List<SupportTicketResponseDTO> result = supportTicketService.getAllTickets(null, null, null);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllTickets_Vendor_Flight_EmptyFlights() {
        SupportTicket t1 = SupportTicket.builder()
                .id(UUID.randomUUID())
                .externalServiceSource("Flight")
                .externalBookingId("B-1")
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("FlightAirline");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("AIRLINE-1");

        when(supportTicketRepository.findByVendor(eq("Flight"), any(), any(), any(Sort.class)))
                .thenReturn(Arrays.asList(t1));

        // PERUBAHAN: Service query langsung dari repo
        when(supportTicketRepository.findByExternalServiceSourceAndDeletedAtIsNull("Flight"))
                .thenReturn(Arrays.asList(t1));

        List<SupportTicketResponseDTO> result = supportTicketService.getAllTickets(null, null, null);

        // Sekarang return 1 ticket (tidak empty lagi)
        assertEquals(1, result.size());
    }

    // ========================== UPDATE STATUS - EDGE CASES ==========================

    @Test
    void testUpdateTicketStatus_InProgressToClosed_Success() {
        supportTicket.setStatus("In Progress");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("ADMIN-1");
        when(jwtUtils.getNameFromJwtToken("valid-token")).thenReturn("Admin One");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(supportTicketRepository.save(any(SupportTicket.class))).thenReturn(supportTicket);
        when(supportProgressRepository.save(any(SupportProgress.class))).thenReturn(new SupportProgress());

        UpdateSupportTicketStatusDTO dto = new UpdateSupportTicketStatusDTO("Closed");
        SupportTicketResponseDTO result = supportTicketService.updateTicketStatus(supportTicket.getId(), dto);

        assertNotNull(result);
        assertEquals("Closed", supportTicket.getStatus());
        verify(supportProgressRepository, times(1)).save(any(SupportProgress.class));
    }

    @Test
    void testUpdateTicketStatus_ClosedToAnything_Fails() {
        supportTicket.setStatus("Closed");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("ADMIN-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        UpdateSupportTicketStatusDTO dto = new UpdateSupportTicketStatusDTO("Open");

        assertThrows(IllegalStateException.class, () -> {
            supportTicketService.updateTicketStatus(supportTicket.getId(), dto);
        });
    }

    @Test
    void testUpdateTicketStatus_InProgressToOpen_Fails() {
        supportTicket.setStatus("In Progress");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("ADMIN-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        UpdateSupportTicketStatusDTO dto = new UpdateSupportTicketStatusDTO("Open");

        assertThrows(IllegalStateException.class, () -> {
            supportTicketService.updateTicketStatus(supportTicket.getId(), dto);
        });
    }

    // ========================== FETCH BOOKING INFO - ALL SOURCES ==========================

    @Test
    void testFetchBookingInfo_Accommodation() {
        supportTicket.setExternalServiceSource("Accommodation");
        supportTicket.setExternalBookingId("ACC-1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(externalApiService.getAccommodationBookingDetail("ACC-1")).thenReturn(new AccommodationDTO());

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertNotNull(result.getBookingInfo());
    }

    @Test
    void testFetchBookingInfo_Rentals() {
        supportTicket.setExternalServiceSource("Rentals");
        supportTicket.setExternalBookingId("RENT-1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(externalApiService.getRentalBookingDetail("RENT-1")).thenReturn(new RentalBookingDTO());

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertNotNull(result.getBookingInfo());
    }

    @Test
    void testFetchBookingInfo_VehicleRental() {
        supportTicket.setExternalServiceSource("Vehicle Rental");
        supportTicket.setExternalBookingId("RENT-2");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(externalApiService.getRentalBookingDetail("RENT-2")).thenReturn(new RentalBookingDTO());

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertNotNull(result.getBookingInfo());
    }

    @Test
    void testFetchBookingInfo_Package() {
        supportTicket.setExternalServiceSource("Package");
        supportTicket.setExternalBookingId("PKG-1");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(externalApiService.getTourPackageDetail("PKG-1")).thenReturn(new TourPackageDTO());

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertNotNull(result.getBookingInfo());
    }

    @Test
    void testFetchBookingInfo_TourPackage() {
        supportTicket.setExternalServiceSource("Tour Package");
        supportTicket.setExternalBookingId("PKG-2");

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(externalApiService.getTourPackageDetail("PKG-2")).thenReturn(new TourPackageDTO());

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());
        assertNotNull(result.getBookingInfo());
    }

    // ========================== GET BOOKING OPTIONS - EDGE CASES ==========================

    @Test
    void testGetBookingOptions_Insurance_EmptyPolicies() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(policyRestService.getAllPolicy(null)).thenReturn(Collections.emptyList());

        List<Object> result = supportTicketService.getBookingOptions("Insurance");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetBookingOptions_External_EmptyBookings() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        doReturn(Collections.emptyList()).when(externalApiService).getCustomerBookings("Flight", "USER-1");

        List<Object> result = supportTicketService.getBookingOptions("Flight");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========================== CONVERT TO DETAIL DTO - WITH DATA ==========================

    @Test
    void testConvertToDetailDTO_WithMessagesAndProgress() {
        TicketMessage message = TicketMessage.builder()
                .id(UUID.randomUUID())
                .senderId("USER-1")
                .senderName("User One")
                .messageBody("Test message")
                .createdAt(LocalDateTime.now())
                .build();

        SupportProgress progress = SupportProgress.builder()
                .id(UUID.randomUUID())
                .text("Test progress")
                .role("Superadmin")
                .userId("ADMIN-1")
                .userName("Admin One")
                .createdAt(LocalDateTime.now())
                .build();

        supportTicket.setMessages(Arrays.asList(message));
        supportTicket.setProgressHistory(Arrays.asList(progress));

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(policyRestService.getPolicyById("POL1")).thenReturn(new PolicyResponseDTO());

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());

        assertNotNull(result);
        assertEquals(1, result.getMessages().size());
        assertEquals(1, result.getProgressHistory().size());
        assertEquals("User One", result.getMessages().get(0).getSenderName());
        assertEquals("Admin One", result.getProgressHistory().get(0).getUserName());
    }

    @Test
    void testConvertToDetailDTO_WithNullNames() {
        TicketMessage message = TicketMessage.builder()
                .id(UUID.randomUUID())
                .senderId("USER-1")
                .senderName(null) // NULL name
                .messageBody("Test")
                .createdAt(LocalDateTime.now())
                .build();

        SupportProgress progress = SupportProgress.builder()
                .id(UUID.randomUUID())
                .text("Progress")
                .role("Superadmin")
                .userId("ADMIN-1")
                .userName(null) // NULL name
                .createdAt(LocalDateTime.now())
                .build();

        supportTicket.setMessages(Arrays.asList(message));
        supportTicket.setProgressHistory(Arrays.asList(progress));

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(policyRestService.getPolicyById("POL1")).thenReturn(new PolicyResponseDTO());

        SupportTicketDetailResponseDTO result = supportTicketService.getTicketDetail(supportTicket.getId());

        // Should fallback to userId when name is null
        assertEquals("USER-1", result.getMessages().get(0).getSenderName());
        assertEquals("ADMIN-1", result.getProgressHistory().get(0).getUserName());
    }

    // ========================== DELETE TICKET - SUPERADMIN ==========================

    @Test
    void testDeleteTicket_Success_Superadmin() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("ADMIN-1");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        supportTicketService.deleteTicket(supportTicket.getId());
        assertNotNull(supportTicket.getDeletedAt());
        verify(supportTicketRepository).save(supportTicket);
    }

    @Test
    void testDeleteTicket_Fail_WrongCustomer() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Customer");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("USER-2"); // Different user

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));

        assertThrows(SecurityException.class, () -> {
            supportTicketService.deleteTicket(supportTicket.getId());
        });
    }

    @Test
    void testDeleteTicket_Fail_Vendor() {
        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("RentalVendor");

        assertThrows(SecurityException.class, () -> {
            supportTicketService.deleteTicket(supportTicket.getId());
        });
    }

    // ========================== ADD PROGRESS - AUTO STATUS UPDATE ==========================

    @Test
    void testAddTicketProgress_NoStatusChange_AlreadyInProgress() {
        supportTicket.setStatus("In Progress"); // Already in progress

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-token");
        when(jwtUtils.getRoleFromJwtToken("valid-token")).thenReturn("Superadmin");
        when(jwtUtils.getIdFromJwtToken("valid-token")).thenReturn("ADMIN-1");
        when(jwtUtils.getNameFromJwtToken("valid-token")).thenReturn("Admin One");

        when(supportTicketRepository.findById(supportTicket.getId())).thenReturn(Optional.of(supportTicket));
        when(supportProgressRepository.save(any(SupportProgress.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateSupportProgressDTO dto = new CreateSupportProgressDTO("Update");
        SupportProgressResponseDTO result = supportTicketService.addTicketProgress(supportTicket.getId(), dto);

        assertNotNull(result);
        // Status should remain "In Progress", not change
        assertEquals("In Progress", supportTicket.getStatus());
    }
}