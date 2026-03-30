package com.example.concairge.booking.mapper;

import com.example.concairge.booking.dto.BookingResponse;
import com.example.concairge.booking.entity.Booking;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    BookingResponse toResponse(Booking booking);
}
