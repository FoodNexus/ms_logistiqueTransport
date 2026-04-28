package com.gestion.transport.transporter.repository;

import com.gestion.transport.transporter.model.Transporter;
import com.gestion.transport.transporter.model.TransporterAvailabilityStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

public interface TransporterRepository extends JpaRepository<Transporter, Long> {

    List<Transporter> findByCompanyDeliveryIdOrderByIdAsc(Long companyDeliveryId);

    List<Transporter> findByCompanyDeliveryIdAndActiveIsTrueAndAvailabilityStatusOrderByIdAsc(
            Long companyDeliveryId, TransporterAvailabilityStatus availabilityStatus);

    Optional<Transporter> findByIdAndCompanyDeliveryId(Long id, Long companyDeliveryId);

    @Query("SELECT t FROM Transporter t " +
           "WHERE t.companyDeliveryId = :companyDeliveryId " +
           "AND t.availabilityStatus = 'AVAILABLE' AND t.active = true " +
           "AND t.id NOT IN (" +
           "   SELECT vu.transporterId FROM VehicleUsage vu " +
           "   WHERE vu.startTime < :endTime AND vu.endTime > :startTime" +
           ")")
    List<Transporter> findAvailableInTimeWindow(
            @Param("companyDeliveryId") Long companyDeliveryId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
