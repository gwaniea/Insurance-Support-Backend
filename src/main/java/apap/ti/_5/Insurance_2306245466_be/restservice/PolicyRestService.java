package apap.ti._5.Insurance_2306245466_be.restservice;

import java.util.List;

import apap.ti._5.Insurance_2306245466_be.restdto.policy.response.PolicyResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.policy.request.CreatePolicyDTO;

public interface PolicyRestService {
    List<PolicyResponseDTO> getAllPolicy(String search);

    PolicyResponseDTO getPolicyById(String id);

    PolicyResponseDTO createPolicy(CreatePolicyDTO createPolicyDTO);

//    String payPolicy(String id);

    Boolean updatePolicyStatusFromCallback(String billId, String status, String policyId);
}
