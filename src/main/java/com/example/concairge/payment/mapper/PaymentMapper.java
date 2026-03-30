package com.example.concairge.payment.mapper;

import com.example.concairge.payment.dto.PaymentStatusResponse;
import com.example.concairge.payment.entity.Payment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    PaymentStatusResponse toStatusResponse(Payment payment);
}
