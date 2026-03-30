package com.example.concairge.apartment.repository;

import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.common.constants.ApartmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApartmentRepository extends JpaRepository<Apartment, Long>, JpaSpecificationExecutor<Apartment> {

    Page<Apartment> findByStatus(ApartmentStatus status, Pageable pageable);

    List<Apartment> findByOwnerId(Long ownerId);

    Page<Apartment> findByOwnerId(Long ownerId, Pageable pageable);

    Page<Apartment> findByOwnerIdAndStatus(Long ownerId, ApartmentStatus status, Pageable pageable);

    @Query("SELECT a FROM Apartment a WHERE a.status = :status AND " +
           "a.city = :city AND a.pricePerMonth BETWEEN :minPrice AND :maxPrice")
    Page<Apartment> findByStatusAndCityAndPriceRange(
            @Param("status") ApartmentStatus status,
            @Param("city") String city,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );

    @Query("SELECT a FROM Apartment a WHERE a.status = 'AVAILABLE' AND " +
           "a.city = :city AND a.bedrooms >= :bedrooms")
    List<Apartment> findAvailableByCity(@Param("city") String city, @Param("bedrooms") Integer bedrooms);

    Optional<Apartment> findByIdAndOwnerId(Long id, Long ownerId);

    boolean existsByIdAndOwnerId(Long id, Long ownerId);

    long countByOwnerId(Long ownerId);

    long countByStatus(ApartmentStatus status);
}
