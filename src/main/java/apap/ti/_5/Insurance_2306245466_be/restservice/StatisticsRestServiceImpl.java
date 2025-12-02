package apap.ti._5.Insurance_2306245466_be.restservice;

import apap.ti._5.Insurance_2306245466_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306245466_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306245466_be.repository.ClaimRepository;
import apap.ti._5.Insurance_2306245466_be.repository.InsurancePlanRepository;
import apap.ti._5.Insurance_2306245466_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306245466_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.DataPointDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.DashboardStatisticsDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.StatisticsResponseDTO;
import apap.ti._5.Insurance_2306245466_be.security.jwt.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsRestServiceImpl implements StatisticsRestService {

    @Autowired
    private OrderedPlanRepository orderedPlanRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private InsurancePlanRepository insurancePlanRepository;
    @Autowired
    private PolicyRepository policyRepository;
    @Autowired
    private ClaimRepository claimRepository;

    private ServiceEnum convertToServiceEnum(String service) {
        if (service == null || service.equalsIgnoreCase("All Services") || service.isEmpty()) {
            return null;
        }
        return switch (service.toLowerCase()) {
            case "accommodation" -> ServiceEnum.Accommodation;
            case "flight" -> ServiceEnum.Flight;
            case "tour package" -> ServiceEnum.Package;
            case "rental" -> ServiceEnum.Rentals;
            default -> null;
        };
    }

    // Menghasilkan data statistik jumlah ordered plan per bulan dalam periode waktu tertentu, difilter berdasarkan jenis layanan.
    @Override
    public StatisticsResponseDTO getOrderedPlanStatistics(String timePeriod, String service) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("InsuranceProvider")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDate;

        int monthsToSubtract = switch (timePeriod != null ? timePeriod : "3 Months") {
            case "6 Months" -> 6;
            case "12 Months" -> 12;
            default -> 3;
        };
        startDate = now.minusMonths(monthsToSubtract).withDayOfMonth(1).toLocalDate().atStartOfDay();

        ServiceEnum serviceEnum = convertToServiceEnum(service);

        List<OrderedPlan> orderedPlans;

        // RBAC IMPLEMENTATION
        if (checkAuthorization("InsuranceProvider")) {
            String token = request.getHeader("Authorization").substring(7);
            String providerId = jwtUtils.getIdFromJwtToken(token);
            orderedPlans = orderedPlanRepository.findByCreatedAtAfterAndServiceAndProviderId(startDate, serviceEnum, providerId);
        } else {
            // Superadmin melihat semua data
            orderedPlans = orderedPlanRepository.findByCreatedAtAfterAndService(startDate, serviceEnum);
        }

        Map<YearMonth, Long> countsByMonth = orderedPlans.stream()
                .collect(Collectors.groupingBy(
                        op -> YearMonth.from(op.getCreatedAt()),
                        Collectors.counting()
                ));

        List<DataPointDTO> dataPoints = new ArrayList<>();
        YearMonth currentMonth = YearMonth.from(startDate);
        YearMonth endMonth = YearMonth.from(now);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM");

        while (!currentMonth.isAfter(endMonth)) {
            String label = currentMonth.format(formatter);
            Long count = countsByMonth.getOrDefault(currentMonth, 0L);
            dataPoints.add(new DataPointDTO(label, count.intValue()));
            currentMonth = currentMonth.plusMonths(1);
        }

        return new StatisticsResponseDTO(dataPoints);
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

    // Menghitung total ringkasan global (total plan, polis, dan klaim) untuk ditampilkan di dashboard.
    @Override
    public DashboardStatisticsDTO getGlobalStats() {
        return DashboardStatisticsDTO.builder()
                .totalInsurancePlans(insurancePlanRepository.countAllByDeletedAtIsNull())
                .totalPolicies(policyRepository.count())
                .totalClaims(claimRepository.count())
                .build();
    }

    // Menghitung distribusi total ordered plan yang dikelompokkan berdasarkan kategori layanan (Flight, Accommodation, dll).
    @Override
    public StatisticsResponseDTO countTotalOrderedPlansByService(){
        if(!checkAuthorization("Superadmin") && !checkAuthorization("InsuranceProvider")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }

        List<Object[]> results;

        // RBAC IMPLEMENTATION
        if (checkAuthorization("InsuranceProvider")) {
            String token = request.getHeader("Authorization").substring(7);
            String providerId = jwtUtils.getIdFromJwtToken(token);
            results = orderedPlanRepository.countTotalOrderedPlansByServiceAndProviderId(providerId);
        } else {
            // Superadmin melihat semua data
            results = orderedPlanRepository.countTotalOrderedPlansByService();
        }

        List<DataPointDTO> dataPoints = new ArrayList<>();
        for (Object[] result : results) {
            String serviceName = result[0].toString();
            Integer count = ((Number) result[1]).intValue();
            dataPoints.add(new DataPointDTO(serviceName, count));
        }

        return new StatisticsResponseDTO(dataPoints);
    }
}