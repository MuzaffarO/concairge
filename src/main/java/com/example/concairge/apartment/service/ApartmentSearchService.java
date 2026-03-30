package com.example.concairge.apartment.service;

import com.example.concairge.apartment.dto.ApartmentListItemResponse;
import com.example.concairge.apartment.dto.ApartmentSearchRequest;
import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.apartment.mapper.ApartmentMapper;
import com.example.concairge.apartment.repository.ApartmentRepository;
import com.example.concairge.common.constants.ApartmentStatus;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApartmentSearchService {

    private final ApartmentRepository apartmentRepository;
    private final ApartmentMapper mapper;

    @Transactional(readOnly = true)
    public Page<ApartmentListItemResponse> searchApartments(ApartmentSearchRequest request) {
        log.info("Searching apartments with filters: city={}, minPrice={}, maxPrice={}",
                request.getCity(), request.getMinPrice(), request.getMaxPrice());

        Specification<Apartment> spec = buildSpecification(request);

        Sort sort = Sort.by(Sort.Direction.fromString(request.getSortDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

        Page<Apartment> apartments = apartmentRepository.findAll(spec, pageable);

        log.info("Found {} apartments matching search criteria", apartments.getTotalElements());

        return apartments.map(mapper::toListItemResponse);
    }

    private Specification<Apartment> buildSpecification(ApartmentSearchRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Only available apartments
            predicates.add(criteriaBuilder.equal(root.get("status"), ApartmentStatus.AVAILABLE));

            // City filter
            if (request.getCity() != null && !request.getCity().isEmpty()) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("city")),
                        request.getCity().toLowerCase()
                ));
            }

            // State filter
            if (request.getState() != null && !request.getState().isEmpty()) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("state")),
                        request.getState().toLowerCase()
                ));
            }

            // Price range
            if (request.getMinPrice() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("pricePerMonth"),
                        request.getMinPrice()
                ));
            }
            if (request.getMaxPrice() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("pricePerMonth"),
                        request.getMaxPrice()
                ));
            }

            // Bedrooms range
            if (request.getMinBedrooms() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("bedrooms"),
                        request.getMinBedrooms()
                ));
            }
            if (request.getMaxBedrooms() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("bedrooms"),
                        request.getMaxBedrooms()
                ));
            }

            // Bathrooms
            if (request.getMinBathrooms() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("bathrooms"),
                        request.getMinBathrooms()
                ));
            }

            // Square feet
            if (request.getMinSquareFeet() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("squareFeet"),
                        request.getMinSquareFeet()
                ));
            }

            // Boolean filters
            if (request.getFurnished() != null && request.getFurnished()) {
                predicates.add(criteriaBuilder.isTrue(root.get("furnished")));
            }
            if (request.getPetsAllowed() != null && request.getPetsAllowed()) {
                predicates.add(criteriaBuilder.isTrue(root.get("petsAllowed")));
            }
            if (request.getParkingAvailable() != null && request.getParkingAvailable()) {
                predicates.add(criteriaBuilder.isTrue(root.get("parkingAvailable")));
            }
            if (request.getGymAvailable() != null && request.getGymAvailable()) {
                predicates.add(criteriaBuilder.isTrue(root.get("gymAvailable")));
            }
            if (request.getPoolAvailable() != null && request.getPoolAvailable()) {
                predicates.add(criteriaBuilder.isTrue(root.get("poolAvailable")));
            }
            if (request.getLaundryAvailable() != null && request.getLaundryAvailable()) {
                predicates.add(criteriaBuilder.isTrue(root.get("laundryAvailable")));
            }

            // Available from date
            if (request.getAvailableFrom() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("availableFrom"),
                        request.getAvailableFrom()
                ));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
