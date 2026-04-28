package com.gestion.transport.vehicle.repository;

import com.gestion.transport.vehicle.model.Vehicle;
import com.gestion.transport.vehicle.model.VehicleStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByCompanyDeliveryIdOrderByIdAsc(Long companyDeliveryId);

    List<Vehicle> findByCompanyDeliveryIdAndActiveIsTrueAndStatusOrderByIdAsc(
            Long companyDeliveryId, VehicleStatus status);

    Optional<Vehicle> findByIdAndCompanyDeliveryId(Long id, Long companyDeliveryId);

    @Query("SELECT v FROM Vehicle v " +
           "WHERE v.companyDeliveryId = :companyDeliveryId " +
           "AND v.status = 'AVAILABLE' AND v.active = true " +
           "AND v.maxWeightKg >= :requiredWeight " +
           "AND v.id NOT IN (" +
           "   SELECT vu.vehicleId FROM VehicleUsage vu " +
           "   WHERE vu.startTime < :endTime AND vu.endTime > :startTime" +
           ")")
    List<Vehicle> findAvailableInTimeWindow(
            @Param("companyDeliveryId") Long companyDeliveryId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("requiredWeight") BigDecimal requiredWeight);
}
