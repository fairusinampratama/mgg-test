package com.mgg.appeals.service;

import com.mgg.appeals.api.AppealDto;
import com.mgg.appeals.api.CreateAppealRequest;
import com.mgg.appeals.api.OfficerResponseRequest;
import com.mgg.appeals.internet.CustomerAppeal;
import com.mgg.appeals.internet.CustomerAppealRepository;
import com.mgg.appeals.intranet.AppealStatus;
import com.mgg.appeals.intranet.StaffAppeal;
import com.mgg.appeals.intranet.StaffAppealRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
public class AppealService {
    private static final Logger log = LoggerFactory.getLogger(AppealService.class);
    private static final String AUTO_CLOSE_REASON = "auto-closed: no customer reply";

    private final CustomerAppealRepository customerAppeals;
    private final StaffAppealRepository staffAppeals;
    private final long autoCloseDays;

    public AppealService(
            CustomerAppealRepository customerAppeals,
            StaffAppealRepository staffAppeals,
            @Value("${app.scheduling.auto-close-days}") long autoCloseDays
    ) {
        this.customerAppeals = customerAppeals;
        this.staffAppeals = staffAppeals;
        this.autoCloseDays = autoCloseDays;
    }

    @Transactional("internetTransactionManager")
    public CustomerAppeal submitAppeal(CreateAppealRequest request) {
        CustomerAppeal appeal = new CustomerAppeal();
        appeal.setCustomerName(request.customerName());
        appeal.setSubject(request.subject());
        appeal.setMessage(request.message());
        appeal.setSubmittedAt(Instant.now());
        return customerAppeals.save(appeal);
    }

    @Transactional("intranetTransactionManager")
    public List<AppealDto> listStaffAppeals() {
        return staffAppeals.findAll().stream()
                .sorted(Comparator.comparing(StaffAppeal::getLastUpdatedAt).reversed())
                .map(AppealDto::from)
                .toList();
    }

    @Transactional("intranetTransactionManager")
    public AppealDto getStaffAppeal(Long id) {
        return staffAppeals.findById(id)
                .map(AppealDto::from)
                .orElseThrow(() -> new EntityNotFoundException("Appeal " + id + " not found"));
    }

    @Transactional("intranetTransactionManager")
    public AppealDto postOfficerResponse(Long id, OfficerResponseRequest request) {
        StaffAppeal appeal = staffAppeals.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Appeal " + id + " not found"));

        Instant now = Instant.now();
        appeal.setOfficerResponse(request.response());
        appeal.setRespondedAt(now);
        appeal.setStatus(AppealStatus.AWAITING_CUSTOMER);
        appeal.setClosedAt(null);
        appeal.setCloseReason(null);
        appeal.setLastUpdatedAt(now);
        return AppealDto.from(staffAppeals.save(appeal));
    }

    @Transactional("intranetTransactionManager")
    public int syncNewAppeals() {
        int copied = 0;
        for (CustomerAppeal customerAppeal : customerAppeals.findAll()) {
            if (staffAppeals.existsById(customerAppeal.getId())) {
                continue;
            }
            copyToStaffWorkflow(customerAppeal);
            copied++;
        }
        return copied;
    }

    @Transactional("intranetTransactionManager")
    public int autoCloseOldAwaitingAppeals() {
        Instant cutoff = Instant.now().minus(autoCloseDays, ChronoUnit.DAYS);
        List<StaffAppeal> staleAppeals = staffAppeals.findByStatusAndRespondedAtBefore(
                AppealStatus.AWAITING_CUSTOMER,
                cutoff
        );

        Instant now = Instant.now();
        for (StaffAppeal appeal : staleAppeals) {
            appeal.setStatus(AppealStatus.CLOSED);
            appeal.setClosedAt(now);
            appeal.setCloseReason(AUTO_CLOSE_REASON);
            appeal.setLastUpdatedAt(now);
            staffAppeals.save(appeal);
            log.info("Auto-closed appeal {} because customer did not reply within {} days", appeal.getId(), autoCloseDays);
        }
        return staleAppeals.size();
    }

    protected void copyToStaffWorkflow(CustomerAppeal customerAppeal) {
        StaffAppeal staffAppeal = new StaffAppeal();
        staffAppeal.setId(customerAppeal.getId());
        staffAppeal.setCustomerName(customerAppeal.getCustomerName());
        staffAppeal.setSubject(customerAppeal.getSubject());
        staffAppeal.setMessage(customerAppeal.getMessage());
        staffAppeal.setSubmittedAt(customerAppeal.getSubmittedAt());
        staffAppeal.setStatus(AppealStatus.OPEN);
        staffAppeal.setLastUpdatedAt(customerAppeal.getSubmittedAt());
        staffAppeals.save(staffAppeal);
        log.info("Copied customer appeal {} into staff workflow", customerAppeal.getId());
    }
}
