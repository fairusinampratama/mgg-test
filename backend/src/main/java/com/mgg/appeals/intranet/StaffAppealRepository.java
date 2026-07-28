package com.mgg.appeals.intranet;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface StaffAppealRepository extends JpaRepository<StaffAppeal, Long> {
    List<StaffAppeal> findByStatusAndRespondedAtBefore(AppealStatus status, Instant cutoff);
}
