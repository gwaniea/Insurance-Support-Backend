package apap.ti._5.Insurance_2306245466_be.repository;

import java.util.List;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.Insurance_2306245466_be.model.InsurancePlan;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;

public interface InsurancePlanRepository extends JpaRepository<InsurancePlan, String>{
    List<InsurancePlan> findAllByDeletedAtIsNull(Sort sort);

    Integer countAllByIdIsNotNull();

    Integer countAllByDeletedAtIsNull();

    InsurancePlan findByIdAndDeletedAtIsNull(String id);

    List<InsurancePlan> findByProviderIdAndDeletedAtIsNull(Sort sort, String providerId);

    @Query("""
       SELECT ip from InsurancePlan ip
       WHERE ip.deletedAt IS NULL AND (
       (:search IS NULL OR :search = '') OR
       LOWER(ip.id) LIKE LOWER(CONCAT('%', :search, '%')) OR
       LOWER(ip.providerId) LIKE LOWER(CONCAT('%', :search, '%')) OR
       LOWER(ip.planName) LIKE LOWER(CONCAT('%', :search, '%')) OR
       LOWER(ip.coverageDetails) LIKE LOWER(CONCAT('%', :search, '%'))
       )
       """)
    List<InsurancePlan> findBySearchKeyword(@Param("search") String search, Sort sort);

    @Query("""
       SELECT ip from InsurancePlan ip
       WHERE ip.deletedAt IS NULL AND ip.providerId = :provId AND (
       (:search IS NULL OR :search = '') OR
       LOWER(ip.id) LIKE LOWER(CONCAT('%', :search, '%')) OR
       LOWER(ip.providerId) LIKE LOWER(CONCAT('%', :search, '%')) OR
       LOWER(ip.planName) LIKE LOWER(CONCAT('%', :search, '%')) OR
       LOWER(ip.coverageDetails) LIKE LOWER(CONCAT('%', :search, '%'))
       )
       """)
    List<InsurancePlan> findBySearchKeywordAndProvId(@Param("search") String search, Sort sort, @Param("provId") String provId);

}
