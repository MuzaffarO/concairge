package com.example.concairge.apartment.repository;

import com.example.concairge.apartment.entity.ApartmentAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApartmentAlertRepository extends JpaRepository<ApartmentAlert, Long> {

    List<ApartmentAlert> findByApartmentIdAndActiveTrue(Long apartmentId);

    List<ApartmentAlert> findByApartmentId(Long apartmentId);

    void deleteByApartmentId(Long apartmentId);

    long countByApartmentIdAndActiveTrue(Long apartmentId);
}
