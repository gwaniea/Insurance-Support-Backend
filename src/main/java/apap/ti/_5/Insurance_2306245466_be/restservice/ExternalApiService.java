package apap.ti._5.Insurance_2306245466_be.restservice;

import apap.ti._5.Insurance_2306245466_be.restdto.bill.request.CreateBillRequestDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.bill.response.BillResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.external.*;
import jakarta.servlet.http.HttpServletRequest;
import apap.ti._5.Insurance_2306245466_be.security.jwt.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExternalApiService {
    @Autowired
    private RestTemplate restTemplate;

    @Value("${external.vehicle-be-url}")
    private String vehicleUrl;

    @Value("${external.accommodation-be-url}")
    private String accommodationUrl;

    @Value("${external.flight-be-url}")
    private String flightUrl;

    @Value("${external.tour-package-be-url}")
    private String packageUrl;

    @Value("${insurance-be.app.apiKey}")
    private String apiKey;

    @Autowired
    private WebClient webClient;

    @Autowired
    private JwtUtils jwtUtils;

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                headers.set("Authorization", authHeader);
            }
        }

        return headers;
    }

    // Memvalidasi keberadaan ID booking di layanan eksternal (Akomodasi, Penerbangan, Paket Tur, atau Rental) untuk memastikan data referensi valid.
    public Boolean validateBookingId(String id, String serviceType) {
        try {
            if(serviceType.equalsIgnoreCase("Accommodation")){
                String url = accommodationUrl + "/api/bookings/" + id;
                HttpEntity<?> entity = new HttpEntity<>(createHeaders());

                ResponseEntity<BaseResponseDTO<AccommodationDTO>> response = restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<BaseResponseDTO<AccommodationDTO>>() {}
                );
                return response.getBody() != null && response.getBody().getData() != null;
            } else if (serviceType.equalsIgnoreCase("Flight")){
                String url = flightUrl + "/api/bookings/" + id;
                HttpEntity<?> entity = new HttpEntity<>(createHeaders());

                ResponseEntity<BaseResponseDTO<FlightBookingDTO>> response = restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<BaseResponseDTO<FlightBookingDTO>>() {}
                );
                return response.getBody() != null && response.getBody().getData() != null;
            } else if (serviceType.equalsIgnoreCase("Package")){
                String url = packageUrl + "/api/packages/" + id;
                HttpEntity<?> entity = new HttpEntity<>(createHeaders());

                ResponseEntity<TourPackageDTO> response = restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<TourPackageDTO>() {}
                );
                return response.getBody() != null;
            } else if (serviceType.equalsIgnoreCase("Rentals")){
                String url = vehicleUrl + "/api/bookings/" + id;
                HttpEntity<?> entity = new HttpEntity<>(createHeaders());

                ResponseEntity<BaseResponseDTO<RentalBookingDTO>> response = restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<BaseResponseDTO<RentalBookingDTO>>() {}
                );
                return response.getBody() != null && response.getBody().getData() != null;
            }
        } catch (Exception e) {
            System.err.println("Error fetching Data: " + e.getMessage());
            return false;
        }
        return false;
    }

    // Mengambil daftar booking rental kendaraan dari Vehicle BE yang terkait dengan vendor yang sedang login.
    public List<RentalBookingDTO> getRentalBookingsForVendor() {
        try {
            String url = vehicleUrl + "/api/bookings";
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<List<RentalBookingDTO>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<List<RentalBookingDTO>>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }

            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error fetching rental bookings from Vehicle BE: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Mengambil daftar penerbangan yang tersedia dari layanan Flight BE, opsional difilter berdasarkan ID maskapai.
    public List<FlightDTO> getAllFlight(String airlineId) {
        try {
            String url = flightUrl + "/api/flights";
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url);
            if (airlineId != null && !airlineId.isEmpty()) {
                builder.queryParam("airlineId", airlineId);
            }
            String finalUrl = builder.toUriString();

            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<List<FlightDTO>>> response = restTemplate.exchange(
                    finalUrl,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<List<FlightDTO>>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                List<FlightDTO> flights = response.getBody().getData();
                if (airlineId != null && !airlineId.isEmpty()) {
                    for (FlightDTO flight : flights) {
                        flight.setAirlineId(airlineId);
                    }
                }
                return flights;
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error fetching Flight from Flight BE: " + e.getMessage());
            return null;
        }
    }

    // Mengambil daftar booking penumpang untuk nomor penerbangan tertentu dari layanan Flight BE.
    public List<FlightBookingDTO> getBookingsByFlight(String flightNumber) {
        try {
            String url = flightUrl + "/api/bookings";
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url);
            if (flightNumber != null && !flightNumber.isEmpty()) {
                builder.queryParam("flightNumber", flightNumber);
            }
            String finalUrl = builder.toUriString();

            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<List<FlightBookingDTO>>> response = restTemplate.exchange(
                    finalUrl,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<List<FlightBookingDTO>>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error fetching Bookings from Flight BE: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Mengambil seluruh data properti penginapan dari layanan Accommodation BE.
    public List<PropertyDTO> getAllProperties() {
        try {
            String url = accommodationUrl + "/api/property";
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<List<PropertyDTO>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<List<PropertyDTO>>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error fetching properties from Accommodation BE: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Mengambil seluruh data pemesanan akomodasi yang tercatat di layanan Accommodation BE.
    public List<AccommodationDTO> getAllAccommodationBookings() {
        try {
            String url = accommodationUrl + "/api/bookings";
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<List<AccommodationDTO>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<List<AccommodationDTO>>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error fetching bookings from Accommodation BE: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Mengambil daftar paket wisata yang dimiliki oleh vendor paket tur tertentu dari Tour Package BE.
    public List<TourPackageDTO> getPackagesByVendor() {
        try {
            String url = packageUrl + "/api/packages";
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<List<TourPackageDTO>>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<List<TourPackageDTO>>>() {}
            );

            if (response.getBody() != null) {
                return response.getBody().getData();
            }
            return new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Error fetching packages from Tour Package BE: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Mengambil detail informasi booking akomodasi spesifik dari Accommodation BE berdasarkan ID booking.
    public AccommodationDTO getAccommodationBookingDetail(String bookingId) {
        try {
            String url = accommodationUrl + "/api/bookings/" + bookingId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<AccommodationDTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<AccommodationDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
        } catch (Exception e) {
            System.err.println("Error fetching Accommodation Detail: " + e.getMessage());
        }
        return null;
    }

    // Mengambil detail informasi booking penerbangan spesifik dari Flight BE berdasarkan ID booking.
    public FlightBookingDTO getFlightBookingDetail(String bookingId) {
        try {
            String url = flightUrl + "/api/bookings/" + bookingId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());


            ResponseEntity<BaseResponseDTO<FlightBookingDTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<FlightBookingDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
        } catch (Exception e) {
            System.err.println("Error fetching Flight Detail: " + e.getMessage());
        }
        return null;
    }

    // Mengambil detail informasi booking rental kendaraan spesifik dari Vehicle BE berdasarkan ID booking.
    public RentalBookingDTO getRentalBookingDetail(String bookingId) {
        try {
            String url = vehicleUrl + "/api/bookings/" + bookingId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<RentalBookingDTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<RentalBookingDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
        } catch (Exception e) {
            System.err.println("Error fetching Rental Detail: " + e.getMessage());
        }
        return null;
    }

    // Mengambil detail informasi paket wisata spesifik dari Tour Package BE berdasarkan ID paket.
    public TourPackageDTO getTourPackageDetail(String packageId) {
        try {
            String url = packageUrl + "/api/packages/" + packageId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<TourPackageDTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<TourPackageDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }
        } catch (Exception e) {
            System.err.println("Error fetching Package Detail: " + e.getMessage());
        }
        return null;
    }

    // Mengirim permintaan pembuatan tagihan pembayaran ke layanan eksternal (Flight Service) untuk polis asuransi yang baru dibuat.
    public BillResponseDTO createBill(String policyId, Long amount, String description, String customerId) {
        String url = flightUrl + "/api/bill/create";
        CreateBillRequestDTO requestDTO = CreateBillRequestDTO.builder()
                .amount(amount)
                .description(description)
                .customerId(customerId)
                .serviceName("Insurance")
                .serviceReferenceId(policyId)
                .build();
        try {
            HttpHeaders headers = createHeaders();
            headers.set("API-KEY", apiKey);

            HttpEntity<?> entity = new HttpEntity<>(requestDTO, headers);

            ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<BillResponseDTO>>() {}
            );

            if (response != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            } else {
                throw new RuntimeException("Gagal membuat tagihan: Response kosong dari Flight Service");
            }

        } catch (Exception e) {
            // Handle error, misalnya log error atau lempar custom exception
            throw new RuntimeException("Error saat menghubungi Flight Service: " + e.getMessage());
        }
    }

    // Mengambil riwayat booking milik customer dari berbagai layanan eksternal berdasarkan tipe layanan yang diminta.
    public List<?> getCustomerBookings(String serviceType, String userId) {
        try {
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());


            if (serviceType.equalsIgnoreCase("Accommodation")) {
                String url = accommodationUrl + "/api/bookings";
                ResponseEntity<BaseResponseDTO<List<AccommodationDTO>>> response = restTemplate.exchange(
                        url, HttpMethod.GET, entity, new ParameterizedTypeReference<BaseResponseDTO<List<AccommodationDTO>>>() {}
                );

                if (response.getBody() != null && response.getBody().getData() != null) {
                    return response.getBody().getData();
                }

            } else if (serviceType.equalsIgnoreCase("Flight")) {

                String token = getCurrentToken();
                String userEmail = jwtUtils.getEmailFromJwtToken(token);

                String url = UriComponentsBuilder.fromHttpUrl(flightUrl + "/api/bookings")
                        .queryParam("contactEmail", userEmail)
                        .toUriString();

                ResponseEntity<BaseResponseDTO<List<FlightBookingDTO>>> response = restTemplate.exchange(
                        url, HttpMethod.GET, entity, new ParameterizedTypeReference<BaseResponseDTO<List<FlightBookingDTO>>>() {}
                );
                return response.getBody() != null ? response.getBody().getData() : new ArrayList<>();

            } else if (serviceType.equalsIgnoreCase("Rentals") || serviceType.equalsIgnoreCase("Vehicle Rental")) {
                String url = vehicleUrl + "/api/bookings";
                ResponseEntity<BaseResponseDTO<List<RentalBookingDTO>>> response = restTemplate.exchange(
                        url, HttpMethod.GET, entity, new ParameterizedTypeReference<BaseResponseDTO<List<RentalBookingDTO>>>() {}
                );
                return response.getBody() != null ? response.getBody().getData() : new ArrayList<>();

            } else if (serviceType.equalsIgnoreCase("Package") || serviceType.equalsIgnoreCase("Tour Package")) {
                String url = packageUrl + "/api/packages";
                ResponseEntity<BaseResponseDTO<List<TourPackageDTO>>> response = restTemplate.exchange(
                        url, HttpMethod.GET, entity, new ParameterizedTypeReference<BaseResponseDTO<List<TourPackageDTO>>>() {}
                );
                return response.getBody() != null ? response.getBody().getData() : new ArrayList<>();
            }

        } catch (Exception e) {
            System.err.println("Error fetching customer bookings for " + serviceType + ": " + e.getMessage());
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    private String getCurrentToken() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                return authHeader.substring(7);
            }
        }
        return null;
    }
}
