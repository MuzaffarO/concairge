package com.example.concairge.apartment.mapper;

import com.example.concairge.apartment.dto.*;
import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.apartment.entity.ApartmentAlert;
import com.example.concairge.apartment.entity.ApartmentImage;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ApartmentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "viewCount", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "alerts", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "addressLine1", source = "address")
    Apartment toEntity(CreateApartmentRequest request);

    @Mapping(target = "imageUrls", source = "images")
    @Mapping(target = "alerts", source = "alerts")
    ApartmentDetailResponse toDetailResponse(Apartment apartment);

    @Mapping(target = "primaryImageUrl", expression = "java(getPrimaryImageUrl(apartment))")
    ApartmentListItemResponse toListItemResponse(Apartment apartment);

    ApartmentAlertResponse toAlertResponse(ApartmentAlert alert);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "sourceType", ignore = true)
    @Mapping(target = "sourceUrl", ignore = true)
    @Mapping(target = "viewCount", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "alerts", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "address", ignore = true)
    @Mapping(target = "city", ignore = true)
    @Mapping(target = "state", ignore = true)
    @Mapping(target = "zipCode", ignore = true)
    @Mapping(target = "country", ignore = true)
    @Mapping(target = "latitude", ignore = true)
    @Mapping(target = "longitude", ignore = true)
    @Mapping(target = "addressLine1", ignore = true)
    @Mapping(target = "bedrooms", ignore = true)
    @Mapping(target = "bathrooms", ignore = true)
    @Mapping(target = "squareFeet", ignore = true)
    @Mapping(target = "floorNumber", ignore = true)
    @Mapping(target = "totalFloors", ignore = true)
    void updateEntityFromRequest(UpdateApartmentRequest request, @MappingTarget Apartment apartment);

    default List<String> mapImagesToUrls(List<ApartmentImage> images) {
        if (images == null) {
            return List.of();
        }
        return images.stream()
                .sorted((i1, i2) -> i1.getDisplayOrder().compareTo(i2.getDisplayOrder()))
                .map(ApartmentImage::getImageUrl)
                .toList();
    }

    default String getPrimaryImageUrl(Apartment apartment) {
        if (apartment.getImages() == null || apartment.getImages().isEmpty()) {
            return null;
        }
        return apartment.getImages().stream()
                .filter(ApartmentImage::getIsPrimary)
                .findFirst()
                .map(ApartmentImage::getImageUrl)
                .orElseGet(() -> apartment.getImages().get(0).getImageUrl());
    }
}
