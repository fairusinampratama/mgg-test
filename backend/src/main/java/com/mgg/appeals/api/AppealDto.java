package com.mgg.appeals.api;

import com.mgg.appeals.intranet.AppealStatus;
import com.mgg.appeals.intranet.StaffAppeal;

import java.time.Instant;

public record AppealDto(
        Long id,
        String customerName,
        String subject,
        String message,
        Instant submittedAt,
        AppealStatus status,
        String officerResponse,
        Instant respondedAt,
        Instant closedAt,
        String closeReason,
        Instant lastUpdatedAt
) {
    public static AppealDto from(StaffAppeal appeal) {
        return new AppealDto(
                appeal.getId(),
                appeal.getCustomerName(),
                appeal.getSubject(),
                appeal.getMessage(),
                appeal.getSubmittedAt(),
                appeal.getStatus(),
                appeal.getOfficerResponse(),
                appeal.getRespondedAt(),
                appeal.getClosedAt(),
                appeal.getCloseReason(),
                appeal.getLastUpdatedAt()
        );
    }
}
