package apap.ti._5.Insurance_2306245466_be.restservice;

import apap.ti._5.Insurance_2306245466_be.restdto.bill.request.CreateBillRequestDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.bill.response.BillResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.external.*;
import apap.ti._5.Insurance_2306245466_be.security.jwt.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExternalApiServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private WebClient webClient;

    // Mocks for WebClient chaining
    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;
    @Mock
    private WebClient.RequestBodySpec requestBodySpec;
    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;
    @Mock
    private WebClient.ResponseSpec responseSpec;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private ExternalApiService externalApiService;

    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        // Inject @Value fields
        ReflectionTestUtils.setField(externalApiService, "vehicleUrl", "http://vehicle-be");
        ReflectionTestUtils.setField(externalApiService, "accommodationUrl", "http://accommodation-be");
        ReflectionTestUtils.setField(externalApiService, "flightUrl", "http://flight-be");
        ReflectionTestUtils.setField(externalApiService, "packageUrl", "http://package-be");
        ReflectionTestUtils.setField(externalApiService, "apiKey", "dummy-api-key");

        // Setup Request Context for createHeaders() and getCurrentToken()
        request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    // ========================== VALIDATE BOOKING ID ==========================

    @Test
    void testValidateBookingId_Accommodation_Success() {
        BaseResponseDTO<AccommodationDTO> response = new BaseResponseDTO<>();
        response.setData(new AccommodationDTO());

        when(restTemplate.exchange(
                eq("http://accommodation-be/api/bookings/B-1"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        Boolean result = externalApiService.validateBookingId("B-1", "Accommodation");
        assertTrue(result);
    }

    @Test
    void testValidateBookingId_Flight_Success() {
        BaseResponseDTO<FlightBookingDTO> response = new BaseResponseDTO<>();
        response.setData(new FlightBookingDTO());

        when(restTemplate.exchange(
                eq("http://flight-be/api/bookings/B-1"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        Boolean result = externalApiService.validateBookingId("B-1", "Flight");
        assertTrue(result);
    }

    @Test
    void testValidateBookingId_Package_Success() {
        TourPackageDTO response = new TourPackageDTO();

        when(restTemplate.exchange(
                eq("http://package-be/api/packages/B-1"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        Boolean result = externalApiService.validateBookingId("B-1", "Package");
        assertTrue(result);
    }

    @Test
    void testValidateBookingId_Rentals_Success() {
        BaseResponseDTO<RentalBookingDTO> response = new BaseResponseDTO<>();
        response.setData(new RentalBookingDTO());

        when(restTemplate.exchange(
                eq("http://vehicle-be/api/bookings/B-1"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        Boolean result = externalApiService.validateBookingId("B-1", "Rentals");
        assertTrue(result);
    }

    @Test
    void testValidateBookingId_InvalidServiceType() {
        Boolean result = externalApiService.validateBookingId("B-1", "UnknownService");
        assertFalse(result);
    }

    @Test
    void testValidateBookingId_Exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("API Error"));

        Boolean result = externalApiService.validateBookingId("B-1", "Accommodation");
        assertFalse(result);
    }

    // ========================== GET RENTAL BOOKINGS FOR VENDOR ==========================

    @Test
    void testGetRentalBookingsForVendor_Success() {
        BaseResponseDTO<List<RentalBookingDTO>> response = new BaseResponseDTO<>();
        response.setData(Collections.singletonList(new RentalBookingDTO()));

        when(restTemplate.exchange(
                eq("http://vehicle-be/api/bookings"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        List<RentalBookingDTO> result = externalApiService.getRentalBookingsForVendor();
        assertFalse(result.isEmpty());
    }

    @Test
    void testGetRentalBookingsForVendor_NullBody() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(new ResponseEntity<>(null, HttpStatus.OK));

        List<RentalBookingDTO> result = externalApiService.getRentalBookingsForVendor();
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetRentalBookingsForVendor_Exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Error"));

        List<RentalBookingDTO> result = externalApiService.getRentalBookingsForVendor();
        assertTrue(result.isEmpty());
    }

    // ========================== GET ALL FLIGHT ==========================

    @Test
    void testGetAllFlight_WithAirlineId() {
        BaseResponseDTO<List<FlightDTO>> response = new BaseResponseDTO<>();
        response.setData(Collections.singletonList(new FlightDTO()));

        // URI Matching can be tricky with UriComponentsBuilder, using strict string match here
        // The service uses query param ?airlineId=...
        when(restTemplate.exchange(
                contains("http://flight-be/api/flights"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        List<FlightDTO> result = externalApiService.getAllFlight("AIR-1");
        assertNotNull(result);
        assertEquals("AIR-1", result.get(0).getAirlineId()); // Check if airlineID was set
    }

    @Test
    void testGetAllFlight_Exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Error"));

        List<FlightDTO> result = externalApiService.getAllFlight("AIR-1");
        assertNull(result);
    }

    // ========================== GET BOOKINGS BY FLIGHT ==========================

    @Test
    void testGetBookingsByFlight_Success() {
        BaseResponseDTO<List<FlightBookingDTO>> response = new BaseResponseDTO<>();
        response.setData(Collections.singletonList(new FlightBookingDTO()));

        when(restTemplate.exchange(
                contains("flightNumber=FN-123"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        List<FlightBookingDTO> result = externalApiService.getBookingsByFlight("FN-123");
        assertFalse(result.isEmpty());
    }

    @Test
    void testGetBookingsByFlight_Exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Error"));

        List<FlightBookingDTO> result = externalApiService.getBookingsByFlight("FN-123");
        assertTrue(result.isEmpty());
    }

    // ========================== GET ALL PROPERTIES ==========================

    @Test
    void testGetAllProperties_Success() {
        BaseResponseDTO<List<PropertyDTO>> response = new BaseResponseDTO<>();
        response.setData(Collections.singletonList(new PropertyDTO()));

        when(restTemplate.exchange(
                eq("http://accommodation-be/api/property"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        List<PropertyDTO> result = externalApiService.getAllProperties();
        assertFalse(result.isEmpty());
    }

    @Test
    void testGetAllProperties_Exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Error"));

        List<PropertyDTO> result = externalApiService.getAllProperties();
        assertTrue(result.isEmpty());
    }

    // ========================== GET ALL ACCOMMODATION BOOKINGS ==========================

    @Test
    void testGetAllAccommodationBookings_Success() {
        BaseResponseDTO<List<AccommodationDTO>> response = new BaseResponseDTO<>();
        response.setData(Collections.singletonList(new AccommodationDTO()));

        when(restTemplate.exchange(
                eq("http://accommodation-be/api/bookings"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        List<AccommodationDTO> result = externalApiService.getAllAccommodationBookings();
        assertFalse(result.isEmpty());
    }

    @Test
    void testGetAllAccommodationBookings_Exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Error"));

        List<AccommodationDTO> result = externalApiService.getAllAccommodationBookings();
        assertTrue(result.isEmpty());
    }

    // ========================== GET PACKAGES BY VENDOR ==========================

    @Test
    void testGetPackagesByVendor_Success() {
        BaseResponseDTO<List<TourPackageDTO>> response = new BaseResponseDTO<>();
        response.setData(Collections.singletonList(new TourPackageDTO()));

        when(restTemplate.exchange(
                eq("http://package-be/api/packages"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        List<TourPackageDTO> result = externalApiService.getPackagesByVendor();
        assertFalse(result.isEmpty());
    }

    @Test
    void testGetPackagesByVendor_Exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Error"));

        List<TourPackageDTO> result = externalApiService.getPackagesByVendor();
        assertTrue(result.isEmpty());
    }

    // ========================== GET DETAIL METHODS ==========================

    @Test
    void testGetAccommodationBookingDetail_Success() {
        BaseResponseDTO<AccommodationDTO> response = new BaseResponseDTO<>();
        response.setData(new AccommodationDTO());

        when(restTemplate.exchange(eq("http://accommodation-be/api/bookings/B-1"), any(), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        assertNotNull(externalApiService.getAccommodationBookingDetail("B-1"));
    }

    @Test
    void testGetAccommodationBookingDetail_Exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Error"));
        assertNull(externalApiService.getAccommodationBookingDetail("B-1"));
    }

    @Test
    void testGetFlightBookingDetail_Success() {
        BaseResponseDTO<FlightBookingDTO> response = new BaseResponseDTO<>();
        response.setData(new FlightBookingDTO());

        when(restTemplate.exchange(eq("http://flight-be/api/bookings/B-1"), any(), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        assertNotNull(externalApiService.getFlightBookingDetail("B-1"));
    }

    @Test
    void testGetFlightBookingDetail_Exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Error"));
        assertNull(externalApiService.getFlightBookingDetail("B-1"));
    }

    @Test
    void testGetRentalBookingDetail_Success() {
        BaseResponseDTO<RentalBookingDTO> response = new BaseResponseDTO<>();
        response.setData(new RentalBookingDTO());

        when(restTemplate.exchange(eq("http://vehicle-be/api/bookings/B-1"), any(), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        assertNotNull(externalApiService.getRentalBookingDetail("B-1"));
    }

    @Test
    void testGetRentalBookingDetail_Exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Error"));
        assertNull(externalApiService.getRentalBookingDetail("B-1"));
    }

    @Test
    void testGetTourPackageDetail_Success() {
        BaseResponseDTO<TourPackageDTO> response = new BaseResponseDTO<>();
        response.setData(new TourPackageDTO());

        when(restTemplate.exchange(eq("http://package-be/api/packages/P-1"), any(), any(), any(ParameterizedTypeReference.class)))
                .thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        assertNotNull(externalApiService.getTourPackageDetail("P-1"));
    }

    @Test
    void testGetTourPackageDetail_Exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Error"));
        assertNull(externalApiService.getTourPackageDetail("P-1"));
    }

    // ========================== CREATE BILL (WEBCLIENT) ==========================

    @Test
    void testCreateBill_Success() {
        BillResponseDTO mockBill = new BillResponseDTO();
        mockBill.setBillId("BILL-123");
        BaseResponseDTO<BillResponseDTO> apiResponse = new BaseResponseDTO<>();
        apiResponse.setData(mockBill);

        // PERBAIKAN: Service menggunakan RestTemplate, bukan WebClient!
        when(restTemplate.exchange(
                eq("http://flight-be/api/bill/create"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(apiResponse, HttpStatus.OK));

        BillResponseDTO result = externalApiService.createBill("POL1", 1000L, "Desc", "CUST-1");

        assertNotNull(result);
        assertEquals("BILL-123", result.getBillId());
    }

    @Test
    void testCreateBill_Failure_NullData() {
        BaseResponseDTO<BillResponseDTO> apiResponse = new BaseResponseDTO<>();
        apiResponse.setData(null); // NULL data

        when(restTemplate.exchange(
                eq("http://flight-be/api/bill/create"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(apiResponse, HttpStatus.OK));

        Exception exception = assertThrows(RuntimeException.class, () -> {
            externalApiService.createBill("POL1", 1000L, "Desc", "CUST-1");
        });

        assertTrue(exception.getMessage().contains("Gagal membuat tagihan"));
    }

    @Test
    void testCreateBill_WebClientException() {
        // Service menggunakan RestTemplate
        when(restTemplate.exchange(
                anyString(),
                any(HttpMethod.class),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenThrow(new RuntimeException("Connection Refused"));

        Exception exception = assertThrows(RuntimeException.class, () -> {
            externalApiService.createBill("POL1", 1000L, "Desc", "CUST-1");
        });

        assertTrue(exception.getMessage().contains("Error saat menghubungi Flight Service"));
    }

    // ========================== GET CUSTOMER BOOKINGS ==========================

    @Test
    void testGetCustomerBookings_Accommodation() {
        BaseResponseDTO<List<AccommodationDTO>> response = new BaseResponseDTO<>();
        response.setData(Collections.singletonList(new AccommodationDTO()));

        when(restTemplate.exchange(
                eq("http://accommodation-be/api/bookings"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        List<?> result = externalApiService.getCustomerBookings("Accommodation", "U-1");
        assertFalse(result.isEmpty());
    }

    @Test
    void testGetCustomerBookings_Flight() {
        // Needs JwtUtils extraction
        when(jwtUtils.getEmailFromJwtToken("valid-token")).thenReturn("test@email.com");

        BaseResponseDTO<List<FlightBookingDTO>> response = new BaseResponseDTO<>();
        response.setData(Collections.singletonList(new FlightBookingDTO()));

        when(restTemplate.exchange(
                contains("contactEmail=test@email.com"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        List<?> result = externalApiService.getCustomerBookings("Flight", "U-1");
        assertFalse(result.isEmpty());
    }

    @Test
    void testGetCustomerBookings_Rentals() {
        BaseResponseDTO<List<RentalBookingDTO>> response = new BaseResponseDTO<>();
        response.setData(Collections.singletonList(new RentalBookingDTO()));

        when(restTemplate.exchange(
                eq("http://vehicle-be/api/bookings"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        List<?> result = externalApiService.getCustomerBookings("Rentals", "U-1");
        assertFalse(result.isEmpty());
    }

    @Test
    void testGetCustomerBookings_Package() {
        BaseResponseDTO<List<TourPackageDTO>> response = new BaseResponseDTO<>();
        response.setData(Collections.singletonList(new TourPackageDTO()));

        when(restTemplate.exchange(
                eq("http://package-be/api/packages"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(new ResponseEntity<>(response, HttpStatus.OK));

        List<?> result = externalApiService.getCustomerBookings("Tour Package", "U-1");
        assertFalse(result.isEmpty());
    }

    @Test
    void testGetCustomerBookings_Exception() {
        when(restTemplate.exchange(anyString(), any(), any(), any(ParameterizedTypeReference.class)))
                .thenThrow(new RuntimeException("Error"));

        List<?> result = externalApiService.getCustomerBookings("Accommodation", "U-1");
        assertTrue(result.isEmpty());
    }
}