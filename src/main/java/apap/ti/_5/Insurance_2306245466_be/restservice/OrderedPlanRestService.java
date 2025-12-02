package apap.ti._5.Insurance_2306245466_be.restservice;

import apap.ti._5.Insurance_2306245466_be.model.InsurancePlan;
import apap.ti._5.Insurance_2306245466_be.model.OrderedPlan;
import apap.ti._5.Insurance_2306245466_be.model.Policy;
import apap.ti._5.Insurance_2306245466_be.restdto.orderedplan.response.OrderedPlanResponseDTO;

import java.util.List;

public interface OrderedPlanRestService {
    List<OrderedPlanResponseDTO> getOrderedPlansByInsurancePlanId(String insurancePlanId);

    List<OrderedPlanResponseDTO> getOrderedPlansByPolicyId(String policyId);

    OrderedPlanResponseDTO getOrderedPlanById(String id);

    Boolean checkIfAllAccepted(String policyId);

    Boolean checkIfAnyAccepted(String policyId);

    Boolean checkIfAllRejectedAndExpired(String policyId);

    OrderedPlan createOrderedPlan(Integer id, Policy policy, InsurancePlan insurancePlan);

}
