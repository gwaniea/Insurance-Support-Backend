package apap.ti._5.Insurance_2306245466_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import apap.ti._5.Insurance_2306245466_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306245466_be.model.ServiceEnum;
import apap.ti._5.Insurance_2306245466_be.repository.InsurancePlanRepository;
import apap.ti._5.Insurance_2306245466_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306245466_be.restdto.bill.response.BillResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.policy.request.CreatePolicyDTO;
import apap.ti._5.Insurance_2306245466_be.security.jwt.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import apap.ti._5.Insurance_2306245466_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306245466_be.model.Policy;
import apap.ti._5.Insurance_2306245466_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306245466_be.restdto.policy.response.PolicyResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.ExternalApiService;
import org.springframework.util.StringUtils;

@Service
public class PolicyRestServiceImpl implements PolicyRestService {
    @Autowired
    private PolicyRepository policyRepository;
    @Autowired
    private InsurancePlanRepository insurancePlanRepository;
    @Autowired
    private OrderedPlanRepository orderedPlanRepository;
    @Autowired
    private OrderedPlanRestService orderedPlanRestService;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private HttpServletRequest request;
    @Autowired
    private ExternalApiService externalApiService;

    private PolicyResponseDTO convertToDTO(Policy policy) {
        List<String> orderedPlansId = new ArrayList<>();
        for (OrderedPlan orderedPlan : policy.getOrderedPlans()) {
            orderedPlansId.add(orderedPlan.getId());
        }
        return PolicyResponseDTO.builder()
                .id(policy.getId())
                .bookingId(policy.getBookingId())
                .userId(policy.getUserId())
                .startDate(policy.getStartDate())
                .status(policy.getStatus())
                .service(policy.getService())
                .totalCoverage(policy.getTotalCoverage())
                .totalPrice(policy.getTotalPrice())
                .orderedPlansId(orderedPlansId)
                .plansAmount(orderedPlansId.size())
                .createdAt(policy.getCreatedAt().toString())
                .updatedAt(policy.getUpdatedAt().toString())
                .build();
    }

    // Mengambil semua data polis asuransi dengan filter pencarian keyword dan pembatasan akses data berdasarkan role pengguna.
    @Override
    public List<PolicyResponseDTO> getAllPolicy(String search) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("Customer")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        List<Policy> policies;
        Sort sort = Sort.by("createdAt").ascending();
        if(checkAuthorization("Customer")){
            String token = request.getHeader("Authorization").substring(7);
            String userId = jwtUtils.getIdFromJwtToken(token);
            policies = policyRepository.findBySearchKeywordAndUserId(sort, userId, search);
        } else{
            policies = policyRepository.findBySearchKeyword(search, sort);
        }
        for (Policy policy : policies) {
            orderedPlanRestService.checkIfAllRejectedAndExpired(policy.getId());
        }
        return policies.stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Mengambil detail lengkap data polis asuransi berdasarkan ID, termasuk status terkini.
    @Override
    public PolicyResponseDTO getPolicyById(String id) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("Customer")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        Policy policy = policyRepository.findPolicyById(id);
        if (policy == null) {
            return null;
        }
        orderedPlanRestService.checkIfAllRejectedAndExpired(policy.getId());
        return convertToDTO(policy);
    }

    // Memproses pembuatan polis asuransi baru, memvalidasi booking eksternal, menghitung total harga, dan memicu pembuatan tagihan.
    @Override
    public PolicyResponseDTO createPolicy(CreatePolicyDTO createPolicyDTO) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("Customer")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        String token = request.getHeader("Authorization").substring(7);
        String userId = jwtUtils.getIdFromJwtToken(token);

        Boolean isValidBooking = externalApiService.validateBookingId(
                createPolicyDTO.getBookingId(),
                createPolicyDTO.getService().toString()
        );

        if(!isValidBooking){
            return null;
        }

        int currentId = policyRepository.countAllByIdIsNotNull() + 1;
        String id = "POL" + String.valueOf(currentId);
        List<InsurancePlan> insurancePlans = new ArrayList<>();
        List<OrderedPlan> orderedPlans = new ArrayList<>();
        Integer totalPrice = 0;
        Integer totalCoverage = 0;

        Policy policy = Policy.builder()
                .id(id)
                .bookingId(createPolicyDTO.getBookingId())
                .userId(userId)
                .startDate(LocalDate.now())
                .status("Created")
                .service(createPolicyDTO.getService())
                .totalCoverage(totalCoverage)
                .totalPrice(totalPrice)
                .build();

        for(String idPlan : createPolicyDTO.getInsurancePlanId()) {
            InsurancePlan plan = insurancePlanRepository.findByIdAndDeletedAtIsNull(idPlan);

            if (plan == null) {
                return null;
            } else if (insurancePlans.contains(plan)) {
                return null;
            }
            boolean isValidPlan = false;
            for(ServiceEnum service : plan.getApplicableService()){
                if (service.equals(createPolicyDTO.getService())) {
                    isValidPlan = true;
                    break;
                }
            }
            if(!isValidPlan){
                return null;
            }
            OrderedPlan orderedPlan = orderedPlanRestService.createOrderedPlan(insurancePlans.size(), policy, plan);
             insurancePlans.add(plan);
             orderedPlans.add(orderedPlan);
             totalPrice += plan.getPrice();
             totalCoverage += plan.getCoverage();

        }

        Policy savedPolicy = policyRepository.save(policy);
        orderedPlanRepository.saveAll(orderedPlans);
        savedPolicy = savedPolicy.toBuilder()
                .totalCoverage(totalCoverage)
                .totalPrice(totalPrice)
                .orderedPlans(orderedPlans)
                .build();
        policyRepository.save(savedPolicy);

        try {
            BillResponseDTO billResponse = externalApiService.createBill(
                    savedPolicy.getId(),
                    Long.valueOf(savedPolicy.getTotalPrice()),
                    "Pembayaran Asuransi untuk Booking " + savedPolicy.getBookingId(),
                    userId
            );
            if (billResponse.getBillId() == null) {
                throw new Exception("Id Bill kosong");
            }
        } catch (Exception e) {
            System.err.println("Gagal membuat bill: " + e.getMessage());
        }

        return convertToDTO(savedPolicy);
    }

    // Memperbarui status pembayaran polis (Paid/Failed) berdasarkan hasil callback dari sistem billing eksternal.
    @Override
    public Boolean updatePolicyStatusFromCallback(String billId, String status, String policyId) {
        Policy policy = policyRepository.findPolicyById(policyId);

        if (policy == null) return false;

        if (policy.getStatus().equalsIgnoreCase("Expired") || policy.getStatus().equalsIgnoreCase("Paid")) {
            return false;
        }

        if ("PAID".equalsIgnoreCase(status)) {

            policy = policy.toBuilder()
                    .status("Paid")
                    .updatedAt(LocalDateTime.now())
                    .build();
            policyRepository.save(policy);

            Sort sort = Sort.by("createdAt").ascending();
            List<OrderedPlan> orderedPlans = orderedPlanRepository.findOrderedPlanByPolicyId(policy.getId(), sort);

            List<OrderedPlan> savedOrderedPlans = new ArrayList<>();
            for(OrderedPlan orderedPlan : orderedPlans){
                orderedPlan = orderedPlan.toBuilder()
                        .status("Paid")
                        .updatedAt(LocalDateTime.now())
                        .build();
                savedOrderedPlans.add(orderedPlan);
            }
            orderedPlanRepository.saveAll(savedOrderedPlans);
            return true;
        } else if ("FAILED".equalsIgnoreCase(status)) {
            return false;
        }

        return false;
    }

//    @Override
//    public String payPolicy(String id){
//        Policy policy = policyRepository.findPolicyById(id);
//
//        if (policy == null) {
//            throw new IllegalArgumentException("Policy tidak ditemukan.");
//        }
//
//        boolean isExpired = orderedPlanRestService.checkIfAllRejectedAndExpired(policy.getId());
//
//        if (isExpired) {
//            throw new IllegalStateException("Policy sudah kadaluarsa (Expired), tidak dapat melakukan pembayaran.");
//        }
//
//        if (!"Created".equalsIgnoreCase(policy.getStatus())) {
//            throw new IllegalStateException("Status Policy tidak valid untuk pembayaran. Status saat ini: " + policy.getStatus());
//        }
//
//        if (policy.getPaymentUrl() == null || policy.getPaymentUrl().isEmpty()) {
//            throw new IllegalStateException("Link pembayaran belum tersedia. Silakan hubungi admin.");
//        }
//
//        return policy.getPaymentUrl();
//    }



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
}
