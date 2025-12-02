package apap.ti._5.Insurance_2306245466_be.restservice;

import java.util.List;

import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.ClaimAcceptDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.ClaimRejectDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.CreateClaimDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.response.ClaimResponseDTO;

public interface ClaimRestService {
    List<ClaimResponseDTO> getAllClaims(String search, String status, String insurancePlanId);

    List<ClaimResponseDTO> getAllCustClaims(String orderedPlanId);

    ClaimResponseDTO getClaimById(String id);

    Boolean processClaim(ClaimAcceptDTO claimAcceptDTO, ClaimRejectDTO claimRejectDTO);

    ClaimResponseDTO createClaim(CreateClaimDTO createClaimDTO);

    Boolean checkIfClaimed(String orderedPlanId);

    Boolean checkIfAllRejected(String orderedPlanId);
}