package apap.ti._5.Insurance_2306245466_be.repository;

import java.util.List;

import apap.ti._5.Insurance_2306245466_be.model.InsurancePlan;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.Insurance_2306245466_be.model.Policy;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PolicyRepository extends JpaRepository<Policy, String>{
    @Query("""
       SELECT p from Policy p
       WHERE (
       (:search IS NULL OR :search = '') OR
       LOWER(p.id) LIKE LOWER(CONCAT('%', :search, '%')) OR
       LOWER(p.userId) LIKE LOWER(CONCAT('%', :search, '%')) OR
       LOWER(p.status) LIKE LOWER(CONCAT('%', :search, '%'))
       )
       """)
    List<Policy> findBySearchKeyword(@Param("search") String search, Sort sort);

    Policy findPolicyById(String id);

    Integer countAllByIdIsNotNull();

    @Query("""
       SELECT p from Policy p
       WHERE p.userId = :userId AND (
       (:search IS NULL OR :search = '') OR
       LOWER(p.id) LIKE LOWER(CONCAT('%', :search, '%')) OR
       LOWER(p.status) LIKE LOWER(CONCAT('%', :search, '%'))
       )
       """)
    List<Policy> findBySearchKeywordAndUserId(Sort sort, String userId, @Param("search") String search);

    List<Policy> findPolicyByUserId(String userId, Sort sort);
}
