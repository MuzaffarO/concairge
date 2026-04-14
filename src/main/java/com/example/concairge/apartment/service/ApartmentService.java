package com.example.concairge.apartment.service;

import com.example.concairge.apartment.dto.*;
import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.apartment.entity.ApartmentAlert;
import com.example.concairge.apartment.entity.ApartmentImage;
import com.example.concairge.apartment.mapper.ApartmentMapper;
import com.example.concairge.apartment.repository.ApartmentAlertRepository;
import com.example.concairge.apartment.repository.ApartmentImageRepository;
import com.example.concairge.apartment.repository.ApartmentRepository;
import com.example.concairge.booking.repository.BookingRepository;
import com.example.concairge.common.constants.ApartmentStatus;
import com.example.concairge.common.constants.ErrorCodes;
import com.example.concairge.common.exception.BusinessException;
import com.example.concairge.common.exception.ConflictException;
import com.example.concairge.common.exception.NotFoundException;
import com.example.concairge.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApartmentService {

    private final ApartmentRepository apartmentRepository;
    private final ApartmentImageRepository imageRepository;
    private final ApartmentAlertRepository alertRepository;
    private final BookingRepository bookingRepository;
    private final ApartmentMapper mapper;

    @Transactional
    public ApartmentDetailResponse createApartment(Long ownerId, CreateApartmentRequest request) {
        log.info("Creating apartment for owner: {}", ownerId);

        Apartment apartment = mapper.toEntity(request);
        apartment.setOwnerId(ownerId);
        apartment.setStatus(ApartmentStatus.AVAILABLE);
        apartment.setViewCount(0);

        apartment = apartmentRepository.save(apartment);

        // Add images if provided
        if (request.getImageUrls() != null && !request.getImageUrls().isEmpty()) {
            addImages(apartment, request.getImageUrls());
        }

        log.info("Apartment created with ID: {}", apartment.getId());
        return mapper.toDetailResponse(apartment);
    }

    @Transactional
    public ApartmentDetailResponse updateApartment(Long apartmentId, Long ownerId, UpdateApartmentRequest request) {
        log.info("Updating apartment: {} for owner: {}", apartmentId, ownerId);

        Apartment apartment = apartmentRepository.findByIdAndOwnerId(apartmentId, ownerId)
                .orElseThrow(() -> new NotFoundException("Apartment not found or you don't have permission"));

        mapper.updateEntityFromRequest(request, apartment);
        apartment = apartmentRepository.save(apartment);

        log.info("Apartment updated: {}", apartmentId);
        return mapper.toDetailResponse(apartment);
    }

    @Transactional
    public void deleteApartment(Long apartmentId, Long ownerId) {
        log.info("Deleting apartment: {} for owner: {}", apartmentId, ownerId);

        Apartment apartment = apartmentRepository.findByIdAndOwnerId(apartmentId, ownerId)
                .orElseThrow(() -> new NotFoundException("Apartment not found or you don't have permission"));

        if (bookingRepository.existsByApartmentId(apartmentId)) {
            throw new ConflictException(
                    ErrorCodes.CONFLICT,
                    "Cannot delete apartment with existing bookings. Cancel or complete related bookings first."
            );
        }

        apartmentRepository.delete(apartment);
        log.info("Apartment deleted: {}", apartmentId);
    }

    @Transactional(readOnly = true)
    public ApartmentDetailResponse getApartmentById(Long apartmentId) {
        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new NotFoundException("Apartment not found"));

        return mapper.toDetailResponse(apartment);
    }

    @Transactional
    public ApartmentDetailResponse getApartmentByIdAndIncrementView(Long apartmentId) {
        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new NotFoundException("Apartment not found"));

        apartment.incrementViewCount();
        apartmentRepository.save(apartment);

        return mapper.toDetailResponse(apartment);
    }

    @Transactional(readOnly = true)
    public Page<ApartmentListItemResponse> getAllApartments(int page, int size, String sortBy, String sortDirection) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        return apartmentRepository.findAll(pageable)
                .map(mapper::toListItemResponse);
    }

    @Transactional(readOnly = true)
    public Page<ApartmentListItemResponse> getAvailableApartments(int page, int size, String sortBy, String sortDirection) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        return apartmentRepository.findByStatus(ApartmentStatus.AVAILABLE, pageable)
                .map(mapper::toListItemResponse);
    }

    @Transactional(readOnly = true)
    public Page<ApartmentListItemResponse> getMyApartments(Long ownerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return apartmentRepository.findByOwnerId(ownerId, pageable)
                .map(mapper::toListItemResponse);
    }

    @Transactional
    public ApartmentDetailResponse updateApartmentStatus(Long apartmentId, Long ownerId, ApartmentStatus status) {
        log.info("Updating apartment status: {} to {}", apartmentId, status);

        Apartment apartment = apartmentRepository.findByIdAndOwnerId(apartmentId, ownerId)
                .orElseThrow(() -> new NotFoundException("Apartment not found or you don't have permission"));

        apartment.setStatus(status);
        apartment = apartmentRepository.save(apartment);

        log.info("Apartment status updated: {}", apartmentId);
        return mapper.toDetailResponse(apartment);
    }

    @Transactional
    public ApartmentAlertResponse addAlert(Long apartmentId, Long ownerId, ApartmentAlertRequest request) {
        log.info("Adding alert to apartment: {}", apartmentId);

        Apartment apartment = apartmentRepository.findByIdAndOwnerId(apartmentId, ownerId)
                .orElseThrow(() -> new NotFoundException("Apartment not found or you don't have permission"));

        ApartmentAlert alert = ApartmentAlert.builder()
                .apartment(apartment)
                .ownerId(ownerId)
                .title(request.getTitle())
                .message(request.getDescription() != null ? request.getDescription() : request.getTitle())
                .description(request.getDescription())
                .severity(request.getSeverity())
                .active(true)
                .build();

        alert = alertRepository.save(alert);
        log.info("Alert added to apartment: {}", apartmentId);

        return mapper.toAlertResponse(alert);
    }

    @Transactional
    public void resolveAlert(Long apartmentId, Long alertId, Long ownerId) {
        log.info("Resolving alert: {} for apartment: {}", alertId, apartmentId);

        if (!apartmentRepository.existsByIdAndOwnerId(apartmentId, ownerId)) {
            throw new UnauthorizedException("FORBIDDEN", "You don't have permission to manage this apartment");
        }

        ApartmentAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new NotFoundException("Alert not found"));

        if (!alert.getApartment().getId().equals(apartmentId)) {
            throw new BusinessException("Alert does not belong to this apartment");
        }

        alert.setActive(false);
        alert.setResolvedAt(LocalDateTime.now());
        alertRepository.save(alert);

        log.info("Alert resolved: {}", alertId);
    }

    @Transactional(readOnly = true)
    public List<ApartmentAlertResponse> getActiveAlerts(Long apartmentId) {
        List<ApartmentAlert> alerts = alertRepository.findByApartmentIdAndActiveTrue(apartmentId);
        return alerts.stream()
                .map(mapper::toAlertResponse)
                .toList();
    }

    private void addImages(Apartment apartment, List<String> imageUrls) {
        List<ApartmentImage> images = new ArrayList<>();
        for (int i = 0; i < imageUrls.size(); i++) {
            ApartmentImage image = ApartmentImage.builder()
                    .apartment(apartment)
                    .imageUrl(imageUrls.get(i))
                    .displayOrder(i)
                    .isPrimary(i == 0)
                    .build();
            images.add(image);
        }
        imageRepository.saveAll(images);
    }
}
