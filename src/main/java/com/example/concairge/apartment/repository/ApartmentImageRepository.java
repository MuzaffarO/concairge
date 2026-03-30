package com.example.concairge.apartment.repository;

import com.example.concairge.apartment.entity.ApartmentImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApartmentImageRepository extends JpaRepository<ApartmentImage, Long> {

    List<ApartmentImage> findByApartmentIdOrderByDisplayOrderAsc(Long apartmentId);

    Optional<ApartmentImage> findByApartmentIdAndIsPrimaryTrue(Long apartmentId);

    void deleteByApartmentId(Long apartmentId);

    long countByApartmentId(Long apartmentId);
}
