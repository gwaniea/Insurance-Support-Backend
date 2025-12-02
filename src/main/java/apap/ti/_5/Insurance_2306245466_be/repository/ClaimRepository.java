package apap.ti._5.Insurance_2306245466_be.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Sort;

import apap.ti._5.Insurance_2306245466_be.model.Claim;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClaimRepository extends JpaRepository<Claim, String>{
    List<Claim> findAll();

    @Query("""
   SELECT c FROM Claim c
   WHERE
   ( (:search IS NULL OR :search = '') OR
     LOWER(c.id) LIKE LOWER(CONCAT('%', :search, '%')) OR
     LOWER(c.orderedPlan.id) LIKE LOWER(CONCAT('%', :search, '%')) OR
     LOWER(c.orderedPlan.insurancePlan.planName) LIKE LOWER(CONCAT('%', :search, '%'))
   )
   AND
   ( :status IS NULL OR :status = '' OR LOWER(c.status) = LOWER(:status) )
   AND
   ( :insurancePlanId IS NULL OR :insurancePlanId = '' OR c.orderedPlan.insurancePlan.id = :insurancePlanId )
   """)
    List<Claim> findBySearchKeyword(@Param("search") String search,@Param("status") String status, @Param("insurancePlanId") String insurancePlanId, Sort sort);

    List<Claim> findClaimByStatus(String status, Sort sort);

    List<Claim> findClaimByOrderedPlanId(String orderedPlanId, Sort sort);

    List<Claim> findClaimByStatusAndOrderedPlanId(String status, String orderedPlanId, Sort sort);

    Claim findClaimById(String id);
} 
