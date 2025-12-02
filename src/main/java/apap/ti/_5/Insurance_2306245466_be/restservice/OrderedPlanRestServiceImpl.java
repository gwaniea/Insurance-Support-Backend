package apap.ti._5.Insurance_2306245466_be.restservice;

import java.util.ArrayList;
import java.util.List;

import apap.ti._5.Insurance_2306245466_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306245466_be.model.Policy;
import apap.ti._5.Insurance_2306245466_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306245466_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306245466_be.security.jwt.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

import apap.ti._5.Insurance_2306245466_be.model.Claim;
import apap.ti._5.Insurance_2306245466_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306245466_be.restdto.orderedplan.response.OrderedPlanResponseDTO;
import org.springframework.util.StringUtils;

@Service
public class OrderedPlanRestServiceImpl implements OrderedPlanRestService {

    @Autowired
    OrderedPlanRepository orderedPlanRepository;
    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private HttpServletRequest request;

    private OrderedPlanResponseDTO convertToDTO(OrderedPlan orderedPlan) {
        List<String> claimsId = new ArrayList<>();
        for (Claim claim : orderedPlan.getClaims()) {
            claimsId.add(claim.getId());
        }

        boolean isExpired = orderedPlan.getExpiredDate().isBefore(LocalDate.now());

        return OrderedPlanResponseDTO.builder()
                .id(orderedPlan.getId())
                .status(orderedPlan.getStatus())
                .expiredDate(orderedPlan.getExpiredDate().toString())
                .insurancePlanId(orderedPlan.getInsurancePlan().getId())
                .policyId(orderedPlan.getPolicy().getId())
                .claimsId(claimsId)
                .isExpired(isExpired)
                .createdAt(orderedPlan.getCreatedAt().toString())
                .updatedAt(orderedPlan.getUpdatedAt().toString())
                .build();
        }

        // Mengambil daftar pesanan (ordered plans) yang menggunakan ID rencana asuransi tertentu.
    @Override
    public List<OrderedPlanResponseDTO> getOrderedPlansByInsurancePlanId(String insurancePlanId) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("Customer") && !checkAuthorization("InsuranceProvider")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        List<OrderedPlan> orderedPlans = orderedPlanRepository.findOrderedPlanByInsurancePlanId(insurancePlanId);
        for (OrderedPlan orderedPlan : orderedPlans) {
            checkIfAllRejectedAndExpired(orderedPlan.getPolicy().getId());
        }
        List<OrderedPlanResponseDTO> orderedPlanDTO = new ArrayList<>();
        for(OrderedPlan orderedPlan : orderedPlans) {
            orderedPlanDTO.add(convertToDTO(orderedPlan));
        }
        return orderedPlanDTO;
    }

    // Mengambil ordered plans yang tergabung dalam satu ID polis asuransi.
    @Override
    public List<OrderedPlanResponseDTO> getOrderedPlansByPolicyId(String policyId) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("Customer") && !checkAuthorization("InsuranceProvider")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        Sort sort = Sort.by("createdAt").ascending();
        List<OrderedPlan> orderedPlans = orderedPlanRepository.findOrderedPlanByPolicyId(policyId, sort);
        for (OrderedPlan orderedPlan : orderedPlans) {
            checkIfAllRejectedAndExpired(orderedPlan.getPolicy().getId());
        }
        List<OrderedPlanResponseDTO> orderedPlanDTO = new ArrayList<>();
        for (OrderedPlan orderedPlan : orderedPlans) {
            orderedPlanDTO.add(convertToDTO(orderedPlan));
        }
        return orderedPlanDTO;
    }

    //
    @Override
    public OrderedPlanResponseDTO getOrderedPlanById(String orderedPlanId) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("Customer")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        OrderedPlan orderedPlan = orderedPlanRepository.findById(orderedPlanId).orElse(null);
        if (orderedPlan != null) {
            checkIfAllRejectedAndExpired(orderedPlan.getPolicy().getId());
            return convertToDTO(orderedPlan);
        }
        return null;
    }

    // Memeriksa apakah semua item plan dalam sebuah polis telah disetujui atau diklaim sepenuhnya.
    @Override
    public Boolean checkIfAllAccepted(String policyId) {
        List<OrderedPlan> orderedPlans = orderedPlanRepository.findOrderedPlanByPolicyId(policyId, null);
        for (OrderedPlan orderedPlan : orderedPlans) {
            if (orderedPlan.getStatus().equalsIgnoreCase("Rejected")
                    || orderedPlan.getStatus().equalsIgnoreCase("Waiting for Review")
                    || orderedPlan.getStatus().equalsIgnoreCase("Expired")) {
                return false;
            }
        }
        return true;
    }

    // Memeriksa apakah terdapat minimal satu item plan dalam polis yang telah berhasil diklaim (status Claimed).
    @Override
    public Boolean checkIfAnyAccepted(String policyId) {
        List<OrderedPlan> orderedPlans = orderedPlanRepository.findOrderedPlanByPolicyId(policyId, null);
        for (OrderedPlan orderedPlan : orderedPlans) {
            if (orderedPlan.getStatus().equalsIgnoreCase("Claimed")) {
                return true;
            }
        }
        return false;
    }

    // Memeriksa validitas waktu dan status klaim, lalu memperbarui status ordered plan serta polis menjadi 'Expired' jika masa berlakunya habis.
    @Override
    public  Boolean checkIfAllRejectedAndExpired(String policyId) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("Customer") && !checkAuthorization("InsuranceProvider")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        List<OrderedPlan> orderedPlans = orderedPlanRepository.findOrderedPlanByPolicyId(policyId, null);
        if (orderedPlans.isEmpty()) {
            return false;
        }
        boolean result = true;
        for (OrderedPlan orderedPlan : orderedPlans) {
            if (!orderedPlan.getStatus().equalsIgnoreCase("Claimed") && orderedPlan.getExpiredDate().isBefore(LocalDate.now())) {
                orderedPlan = orderedPlan.toBuilder()
                        .status("Expired")
                        .build();
                orderedPlanRepository.save(orderedPlan);
            } else {
                result = false;
            }

        }
        if(result){
            Policy policy = policyRepository.findPolicyById(policyId);
            policy = policy.toBuilder()
                    .status("Expired")
                    .build();
            policyRepository.save(policy);
        }
        return result;
    }

    // Membuat entri ordered plan baru sebagai bagian dari proses pembuatan polis asuransi.
    @Override
    public OrderedPlan createOrderedPlan(Integer id, Policy policy, InsurancePlan insurancePlan) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("Customer")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        String idOP = policy.getId() + "-OP" + String.valueOf(id + 1);
        return OrderedPlan.builder()
                .id(idOP)
                .policy(policy)
                .status("Ordered")
                .expiredDate(LocalDate.now().plusDays(insurancePlan.getExpiredByDays()))
                .insurancePlan(insurancePlan)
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
}
