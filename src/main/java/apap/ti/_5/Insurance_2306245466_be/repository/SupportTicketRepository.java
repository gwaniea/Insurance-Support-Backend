package apap.ti._5.Insurance_2306245466_be.repository;

import apap.ti._5.Insurance_2306245466_be.model.SupportTicket;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, UUID> {

    @Query("SELECT t FROM SupportTicket t WHERE t.deletedAt IS NULL AND " +
            "(:userId IS NULL OR t.userId = :userId) AND " +
            "(:status IS NULL OR t.status = :status) AND " +
            "(:serviceSource IS NULL OR t.externalServiceSource = :serviceSource)")
    List<SupportTicket> findAllByFilters(
            @Param("userId") String userId,
            @Param("status") String status,
            @Param("serviceSource") String serviceSource,
            Sort sort);

    @Query("SELECT t FROM SupportTicket t WHERE t.deletedAt IS NULL AND " +
            "t.userId = :currentUserId AND " +
            "(:status IS NULL OR t.status = :status) AND " +
            "(:serviceSource IS NULL OR t.externalServiceSource = :serviceSource)")
    List<SupportTicket> findByCustomer(
            @Param("currentUserId") String currentUserId,
            @Param("status") String status,
            @Param("serviceSource") String serviceSource,
            Sort sort);

    @Query("SELECT t FROM SupportTicket t WHERE t.deletedAt IS NULL AND " +
            "t.externalServiceSource = :allowedServiceSource AND " +
            "(:userId IS NULL OR t.userId = :userId) AND " +
            "(:status IS NULL OR t.status = :status)")
    List<SupportTicket> findByVendor(
            @Param("allowedServiceSource") String allowedServiceSource,
            @Param("userId") String userId,
            @Param("status") String status,
            Sort sort);

    List<SupportTicket> findByExternalServiceSourceAndDeletedAtIsNull(String externalServiceSource);
}