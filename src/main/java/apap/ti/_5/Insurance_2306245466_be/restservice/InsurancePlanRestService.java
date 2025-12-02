package apap.ti._5.Insurance_2306245466_be.restservice;

import java.util.List;

import apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.request.InsurancePlanCreateDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.request.InsurancePlanUpdateDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.response.InsurancePlanResponseDTO;

public interface InsurancePlanRestService {
    List<InsurancePlanResponseDTO> getAllInsurancePlan(String keyword);
    
    InsurancePlanResponseDTO getInsurancePlanById(String id);

    InsurancePlanResponseDTO createInsurancePlan(InsurancePlanCreateDTO insurancePlanCreateDTO);

    InsurancePlanResponseDTO updateInsurancePlan(InsurancePlanUpdateDTO insurancePlanUpdateDTO);

    Boolean deleteInsurancePlan(String id);

}
