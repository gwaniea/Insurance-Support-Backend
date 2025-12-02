package apap.ti._5.Insurance_2306245466_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import apap.ti._5.Insurance_2306245466_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306245466_be.model.Policy;
import apap.ti._5.Insurance_2306245466_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306245466_be.repository.PolicyRepository;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.ClaimAcceptDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.ClaimRejectDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.CreateClaimDTO;
import apap.ti._5.Insurance_2306245466_be.security.jwt.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import apap.ti._5.Insurance_2306245466_be.model.Claim;
import apap.ti._5.Insurance_2306245466_be.repository.ClaimRepository;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.response.ClaimResponseDTO;
import org.springframework.util.StringUtils;

@Service
public class ClaimRestServiceImpl implements ClaimRestService {
    @Autowired
    ClaimRepository claimRepository;

    @Autowired
    private OrderedPlanRepository orderedPlanRepository;
    @Autowired
    private PolicyRepository policyRepository;
    @Autowired
    private PolicyRestService policyRestService;
    @Autowired
    private OrderedPlanRestService orderedPlanRestService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private HttpServletRequest request;

    private ClaimResponseDTO convertToDTO(Claim claim) {

        ClaimResponseDTO claimDTO = ClaimResponseDTO.builder()
                .id(claim.getId())
                .status(claim.getStatus())
                .proof(claim.getProof())
                .rejectionReason(claim.getRejectionReason())
                .rejectionDescription(claim.getRejectionDescription())
                .rejectionTimestamp(claim.getRejectionTimestamp())
                .acceptedNote(claim.getAcceptedNote())
                .acceptedTimestamp(claim.getAcceptedTimestamp())
                .orderedPlanId(claim.getOrderedPlan().getId())
                .planName(claim.getOrderedPlan().getInsurancePlan().getPlanName())
                .build();
        if(claim.getStatus().equalsIgnoreCase("Waiting for Review")) {
            long daysBetween = ChronoUnit.DAYS.between(claim.getCreatedAt(), LocalDateTime.now());
            claimDTO.setDaysSinceClaimed(Math.toIntExact(daysBetween));
        } else {
            claimDTO.setDaysSinceClaimed(null);
        }

        return claimDTO;
    }

    // Mengambil seluruh data klaim dari database dengan opsi filter berdasarkan kata kunci pencarian, status, dan ID rencana asuransi.
    @Override
    public List<ClaimResponseDTO> getAllClaims(String search, String status, String insurancePlanId) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("InsuranceProvider")) {
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        Sort sort = Sort.by("createdAt").ascending();
        List<ClaimResponseDTO> claimDTO = new ArrayList<>();
        List<Claim> claims = claimRepository.findBySearchKeyword(search, status, insurancePlanId, sort);
        for(Claim claim : claims) {
            orderedPlanRestService.checkIfAllRejectedAndExpired(claim.getOrderedPlan().getId());
            claimDTO.add(convertToDTO(claim));
        }
        return claimDTO;
    }

    // Mengambil daftar klaim spesifik yang diajukan oleh customer untuk sebuah ordered plan tertentu.
    @Override
    public List<ClaimResponseDTO> getAllCustClaims(String orderedPlanId) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("InsuranceProvider") && !checkAuthorization("Customer")) {
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        String token = request.getHeader("Authorization").substring(7);
        String userId = jwtUtils.getIdFromJwtToken(token);

        Sort sort = Sort.by("createdAt").ascending();
        List<ClaimResponseDTO> claimDTO = new ArrayList<>();
        String polId = orderedPlanId.substring(0, orderedPlanId.indexOf("-"));
        List<Policy> policies = policyRepository.findPolicyByUserId(userId, sort);
        Policy policy = policies.stream().anyMatch(e -> e.getId().equals(polId)) ? policyRepository.findPolicyById(polId) : null;
        if(policy == null) {
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        List<OrderedPlan> orderedPlans = orderedPlanRepository.findOrderedPlanByPolicyId(polId, sort);
        if(orderedPlans.stream().noneMatch(e -> e.getId().equals(orderedPlanId))) {
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        List<Claim> claims = claimRepository.findClaimByOrderedPlanId(orderedPlanId, sort);
        for(Claim claim : claims) {
            orderedPlanRestService.checkIfAllRejectedAndExpired(claim.getOrderedPlan().getId());
            claimDTO.add(convertToDTO(claim));
        }
        return claimDTO;
    }

    // Mencari dan mengembalikan detail data klaim berdasarkan ID uniknya.
    @Override
    public ClaimResponseDTO getClaimById(String id) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("InsuranceProvider") && !checkAuthorization("Customer")) {
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        Claim claim = claimRepository.findClaimById(id);
        if(claim == null) {
            return null;
        }
        orderedPlanRestService.checkIfAllRejectedAndExpired(claim.getOrderedPlan().getId());
        return convertToDTO(claim);
    }

    // Memproses keputusan persetujuan atau penolakan klaim, serta memperbarui status ordered plan dan polis terkait secara otomatis.
    @Override
    public Boolean processClaim(ClaimAcceptDTO claimAcceptDTO, ClaimRejectDTO claimRejectDTO) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("InsuranceProvider")) {
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        String claimId = claimRejectDTO != null ? claimRejectDTO.getId() : claimAcceptDTO.getId();
        Claim claim = claimRepository.findClaimById(claimId);
        OrderedPlan orderedPlan = claim.getOrderedPlan();
        Policy policy = orderedPlan.getPolicy();

        if(claim.getStatus().equalsIgnoreCase("Accepted")|| claim.getStatus().equalsIgnoreCase("Rejected")) {
            return false;
        } if (orderedPlan.getExpiredDate().isBefore(LocalDate.now())) {
            return false;
        }
        if (claimRejectDTO != null && claimAcceptDTO == null) {
            claim = claim.toBuilder()
                    .rejectionReason(claimRejectDTO.getRejectionReason())
                    .rejectionDescription(claimRejectDTO.getRejectionDescription())
                    .rejectionTimestamp(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .status("Rejected")
                    .build();
            claimRepository.save(claim);
            if(checkIfAllRejected(orderedPlan.getId())) {
                orderedPlan = orderedPlan.toBuilder()
                        .status("Rejected")
                        .build();
            }else{
                orderedPlan = orderedPlan.toBuilder()
                        .status("Paid")
                        .build();
            }
            orderedPlanRepository.save(orderedPlan);
            if(orderedPlanRestService.checkIfAllRejectedAndExpired(policy.getId())){
                policy = policy.toBuilder()
                        .status("Expired")
                        .updatedAt(LocalDateTime.now())
                        .build();
            }
        } else if (claimRejectDTO == null) {
            claim = claim.toBuilder()
                    .acceptedNote(claimAcceptDTO.getAcceptedNote())
                    .acceptedTimestamp(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .status("Accepted")
                    .build();
            orderedPlan = orderedPlan.toBuilder()
                    .status("Claimed")
                    .build();
            claimRepository.save(claim);
            orderedPlanRepository.save(orderedPlan);
            if(orderedPlanRestService.checkIfAllAccepted(policy.getId())) {
            policy = policy.toBuilder()
                    .status("Fully Claimed")
                    .updatedAt(LocalDateTime.now())
                    .build();
            } else if(orderedPlanRestService.checkIfAnyAccepted(policy.getId())) {
                policy = policy.toBuilder()
                        .status("Partially Claimed")
                        .updatedAt(LocalDateTime.now())
                        .build();
            }
        } else {
            return false;
        }

        policyRepository.save(policy);

        return true;
    }

    // Membuat pengajuan klaim baru untuk sebuah ordered plan yang valid, belum kadaluarsa, dan belum mencapai batas maksimal klaim.
    @Override
    public ClaimResponseDTO createClaim(CreateClaimDTO createClaimDTO){
        if(!checkAuthorization("Superadmin") && !checkAuthorization("Customer")) {
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        List<Claim> existingClaims = claimRepository.findClaimByOrderedPlanId(createClaimDTO.getOrderedPlanId(), null);
        int claimAmount = existingClaims.size();
        OrderedPlan orderedPlan = orderedPlanRepository.findOrderedPlanById(createClaimDTO.getOrderedPlanId());

        if(orderedPlan == null){
            return null;
        } else if (orderedPlan.getExpiredDate().isBefore(LocalDate.now())){
            return null;
        } else if (claimAmount >= 3){
            return null;
        } else if (orderedPlan.getStatus().equalsIgnoreCase("Ordered")) {
            return null;
        }
        for(Claim claim : existingClaims){
            if(claim.getStatus().equalsIgnoreCase("Waiting for Review") || claim.getStatus().equalsIgnoreCase("Accepted")){
                return null;
            }
        }
        String currentId = createClaimDTO.getOrderedPlanId() + "-CLAIM" + (claimAmount + 1);
        Claim claim = Claim.builder()
                .id(currentId)
                .status("Waiting for Review")
                .proof(createClaimDTO.getProof())
                .orderedPlan(orderedPlan)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        orderedPlan = orderedPlan.toBuilder()
                .status("Waiting for review")
                .build();
        orderedPlanRepository.save(orderedPlan);
        return convertToDTO(claimRepository.save(claim));
    }

    // Mengecek apakah sudah ada klaim yang disetujui (Accepted) dalam riwayat pengajuan ordered plan tersebut.
    @Override
    public Boolean checkIfClaimed(String orderedPlanId){
        List<Claim> existingClaims = claimRepository.findClaimByOrderedPlanId(orderedPlanId, null);
        for(Claim claim : existingClaims){
            if(claim.getStatus().equalsIgnoreCase("Accepted")){
                return true;
            }
        }
        return false;
    }

    // Memeriksa apakah seluruh kesempatan pengajuan klaim untuk sebuah ordered plan telah habis dan semuanya berakhir dengan penolakan.
    @Override
    public Boolean checkIfAllRejected(String orderedPlanId) {
        List<Claim> existingClaims = claimRepository.findClaimByOrderedPlanId(orderedPlanId, null);
        if (existingClaims.isEmpty()) {
            return false;
        }
        for (Claim claim : existingClaims) {
            if (claim.getStatus().equalsIgnoreCase("Accepted")) {
                return false;
            }
        }
        return existingClaims.size() >= 3;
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
