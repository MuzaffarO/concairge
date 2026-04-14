package com.example.concairge.scraper.mapper;

import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.common.constants.ApartmentStatus;
import com.example.concairge.common.constants.SourceType;
import com.example.concairge.scraper.dto.ScrapedApartmentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface ScraperMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerId", source = "ownerId")
    @Mapping(target = "status", expression = "java(com.example.concairge.common.constants.ApartmentStatus.AVAILABLE)")
    @Mapping(target = "sourceType", expression = "java(com.example.concairge.common.constants.SourceType.SCRAPED)")
    @Mapping(target = "addressLine1", source = "dto.address")
    @Mapping(target = "latitude", ignore = true)
    @Mapping(target = "longitude", ignore = true)
    @Mapping(target = "securityDeposit", ignore = true)
    @Mapping(target = "floorNumber", ignore = true)
    @Mapping(target = "totalFloors", ignore = true)
    @Mapping(target = "furnished", constant = "false")
    @Mapping(target = "petsAllowed", constant = "false")
    @Mapping(target = "parkingAvailable", constant = "false")
    @Mapping(target = "gymAvailable", constant = "false")
    @Mapping(target = "poolAvailable", constant = "false")
    @Mapping(target = "laundryAvailable", constant = "false")
    @Mapping(target = "availableFrom", ignore = true)
    @Mapping(target = "minimumLeaseMonths", ignore = true)
    @Mapping(target = "viewCount", constant = "0")
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "alerts", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Apartment toApartment(ScrapedApartmentDto dto, Long ownerId);
}
