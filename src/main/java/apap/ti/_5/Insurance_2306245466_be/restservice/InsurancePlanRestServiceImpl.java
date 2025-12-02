package apap.ti._5.Insurance_2306245466_be.restservice;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import apap.ti._5.Insurance_2306245466_be.repository.OrderedPlanRepository;
import apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.request.InsurancePlanCreateDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.request.InsurancePlanUpdateDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.response.InsurancePlanResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.orderedplan.response.OrderedPlanResponseDTO;
import apap.ti._5.Insurance_2306245466_be.security.jwt.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import apap.ti._5.Insurance_2306245466_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306245466_be.repository.InsurancePlanRepository;
import org.springframework.util.StringUtils;

@Service
public class InsurancePlanRestServiceImpl implements InsurancePlanRestService {
    @Autowired
    private InsurancePlanRepository insurancePlanRepository;

    @Autowired
    private OrderedPlanRepository orderedPlanRepository;
    @Autowired
    private OrderedPlanRestService orderedPlanService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private HttpServletRequest request;

    private InsurancePlanResponseDTO convertToDTO(InsurancePlan insurancePlan) {
        return InsurancePlanResponseDTO.builder()
                .id(insurancePlan.getId())
                .providerId(insurancePlan.getProviderId())
                .planName(insurancePlan.getPlanName())
                .price(insurancePlan.getPrice())
                .coverage(insurancePlan.getCoverage())
                .coverageDetails(insurancePlan.getCoverageDetails())
                .applicableService(insurancePlan.getApplicableService())
                .expiredByDays(insurancePlan.getExpiredByDays())
                .createdAt(insurancePlan.getCreatedAt().toString())
                .updatedAt(insurancePlan.getUpdatedAt().toString())
                .build();
    }


    // Mengambil daftar rencana asuransi yang tersedia (belum dihapus), dengan penyesuaian filter data berdasarkan role pengguna.
    @Override
    public List<InsurancePlanResponseDTO> getAllInsurancePlan(String search){
        if(!checkAuthorization("Superadmin") && !checkAuthorization("Customer") && !checkAuthorization("InsuranceProvider")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        String token = request.getHeader("Authorization").substring(7);
        String role = jwtUtils.getRoleFromJwtToken(token);

        Sort sort = Sort.by("createdAt").ascending();
        List<InsurancePlanResponseDTO> insurancePlanResponseDTO = new ArrayList<>();
        List<InsurancePlan> insurancePlans;

        if(role.equalsIgnoreCase("InsuranceProvider")){
            String provId = jwtUtils.getIdFromJwtToken(token);
            if (search != null) {
                insurancePlans = insurancePlanRepository.findBySearchKeywordAndProvId(search, sort, provId);
                for (InsurancePlan insurancePlan : insurancePlans) {
                    insurancePlanResponseDTO.add(convertToDTO(insurancePlan));
                }
                return insurancePlanResponseDTO;
            }
            insurancePlans = insurancePlanRepository.findByProviderIdAndDeletedAtIsNull(sort, provId);
            for(InsurancePlan insurancePlan : insurancePlans) {
                insurancePlanResponseDTO.add(convertToDTO(insurancePlan));
            }
        } else {
            if (search != null) {
                insurancePlans = insurancePlanRepository.findBySearchKeyword(search, sort);
                for (InsurancePlan insurancePlan : insurancePlans) {
                    insurancePlanResponseDTO.add(convertToDTO(insurancePlan));
                }
                return insurancePlanResponseDTO;
            }
            insurancePlans = insurancePlanRepository.findAllByDeletedAtIsNull(sort);
            for(InsurancePlan insurancePlan : insurancePlans) {
                insurancePlanResponseDTO.add(convertToDTO(insurancePlan));
            }
        }
       return insurancePlanResponseDTO;
    }

    // Mengambil detail satu rencana asuransi berdasarkan ID
    @Override
    public InsurancePlanResponseDTO getInsurancePlanById(String id) {
        if(!checkAuthorization("Superadmin") && !checkAuthorization("Customer") && !checkAuthorization("InsuranceProvider")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        InsurancePlan insurancePlan = insurancePlanRepository.findByIdAndDeletedAtIsNull(id);
        return convertToDTO(insurancePlan);
    }


    // Membuat data rencana asuransi baru yang dikaitkan dengan provider asuransi yang sedang login.
    @Override
    public InsurancePlanResponseDTO createInsurancePlan(InsurancePlanCreateDTO insurancePlanCreateDTO){
        if(!checkAuthorization("Superadmin") && !checkAuthorization("InsuranceProvider")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        String token = request.getHeader("Authorization").substring(7);
        String provId = jwtUtils.getIdFromJwtToken(token);
        int currentId = insurancePlanRepository.countAllByIdIsNotNull() + 1;
        String id = "INS" + String.valueOf(currentId);
        InsurancePlan insurancePlan = InsurancePlan.builder()
                .id(id)
                .providerId(provId)
                .planName(insurancePlanCreateDTO.getPlanName())
                .price(insurancePlanCreateDTO.getPrice())
                .coverage(insurancePlanCreateDTO.getCoverage())
                .coverageDetails(insurancePlanCreateDTO.getCoverageDetails())
                .applicableService(insurancePlanCreateDTO.getApplicableService())
                .expiredByDays(insurancePlanCreateDTO.getExpiredByDays())
                .build();

        return convertToDTO(insurancePlanRepository.save(insurancePlan));
    }

    // Memperbarui informasi detail (harga, cakupan, dll) pada rencana asuransi yang sudah ada.
    @Override
    public InsurancePlanResponseDTO updateInsurancePlan(InsurancePlanUpdateDTO insurancePlanUpdateDTO){
        if(!checkAuthorization("Superadmin") && !checkAuthorization("InsuranceProvider")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        InsurancePlan insurancePlan = insurancePlanRepository.findByIdAndDeletedAtIsNull(insurancePlanUpdateDTO.getId());
        if(insurancePlan == null) {
            return null;
        }

        insurancePlan = insurancePlan.toBuilder().
                planName(insurancePlanUpdateDTO.getPlanName()).
                price(insurancePlanUpdateDTO.getPrice()).
                coverage(insurancePlanUpdateDTO.getCoverage()).
                coverageDetails(insurancePlanUpdateDTO.getCoverageDetails()).
                applicableService(insurancePlanUpdateDTO.getApplicableService()).
                expiredByDays(insurancePlanUpdateDTO.getExpiredByDays()).
                build();

        return convertToDTO(insurancePlanRepository.save(insurancePlan));
    }

    // Melakukan penghapusan (soft delete) rencana asuransi jika tidak ada ordered plan aktif yang sedang menggunakannya.
    @Override
    public Boolean deleteInsurancePlan(String id){
        if(!checkAuthorization("Superadmin") && !checkAuthorization("InsuranceProvider")){
            throw new SecurityException("Forbidden: You are not authorized to perform this action");
        }
        InsurancePlan insurancePlan = insurancePlanRepository.findByIdAndDeletedAtIsNull(id);
        if(insurancePlan == null) {
            return null;
        }
        List<OrderedPlanResponseDTO> orderedPlans = orderedPlanService.getOrderedPlansByInsurancePlanId(insurancePlan.getId());
        boolean isDeletable = true;
        for (OrderedPlanResponseDTO orderedPlan : orderedPlans) {
            if(!orderedPlan.isExpired()) {
                isDeletable = false;
                break;
            }
        }
        if(isDeletable){
            insurancePlan.setDeletedAt(LocalDateTime.now());
            insurancePlanRepository.save(insurancePlan);
            return true;
        }
        else{
            return false;
        }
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
