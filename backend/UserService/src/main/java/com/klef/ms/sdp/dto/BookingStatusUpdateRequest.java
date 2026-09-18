package com.klef.ms.sdp.dto;

import com.klef.ms.sdp.entity.BookingStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookingStatusUpdateRequest {

    @NotNull
    private BookingStatus status;
}
