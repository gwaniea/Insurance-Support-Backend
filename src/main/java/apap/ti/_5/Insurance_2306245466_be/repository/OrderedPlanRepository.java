package apap.ti._5.Insurance_2306245466_be.repository;

import apap.ti._5.Insurance_2306245466_be.model.ServiceEnum;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import apap.ti._5.Insurance_2306245466_be.model.OrderedPlan;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderedPlanRepository extends JpaRepository<OrderedPlan, String>{

    List<OrderedPlan> findOrderedPlanByInsurancePlanId(String insurancePlanId);

    List<OrderedPlan> findOrderedPlanByPolicyId(String policyId, Sort sort);

    OrderedPlan findOrderedPlanById(String id);

    @Query("SELECT op FROM OrderedPlan op " +
            "WHERE op.createdAt >= :startDate " +
            "AND (:service IS NULL OR op.policy.service = :service)")
    List<OrderedPlan> findByCreatedAtAfterAndService(
            @Param("startDate") LocalDateTime startDate,
            @Param("service") ServiceEnum service
    );

    @Query("SELECT op FROM OrderedPlan op " +
            "JOIN op.insurancePlan ip " +
            "WHERE op.createdAt >= :startDate " +
            "AND (:service IS NULL OR op.policy.service = :service) " +
            "AND ip.providerId = :providerId")
    List<OrderedPlan> findByCreatedAtAfterAndServiceAndProviderId(
            @Param("startDate") LocalDateTime startDate,
            @Param("service") ServiceEnum service,
            @Param("providerId") String providerId
    );

    @Query("SELECT p.service, COUNT(op) FROM OrderedPlan op JOIN op.policy p GROUP BY p.service")
    List<Object[]> countTotalOrderedPlansByService();

    @Query("SELECT p.service, COUNT(op) FROM OrderedPlan op " +
            "JOIN op.policy p " +
            "JOIN op.insurancePlan ip " +
            "WHERE ip.providerId = :providerId " +
            "GROUP BY p.service")
    List<Object[]> countTotalOrderedPlansByServiceAndProviderId(@Param("providerId") String providerId);

}