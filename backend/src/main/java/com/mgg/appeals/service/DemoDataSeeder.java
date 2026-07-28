package com.mgg.appeals.service;

import com.mgg.appeals.internet.CustomerAppeal;
import com.mgg.appeals.internet.CustomerAppealRepository;
import com.mgg.appeals.intranet.AppealStatus;
import com.mgg.appeals.intranet.StaffAppeal;
import com.mgg.appeals.intranet.StaffAppealRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class DemoDataSeeder implements CommandLineRunner {
    private final CustomerAppealRepository customerAppeals;
    private final StaffAppealRepository staffAppeals;
    private final TransactionTemplate internetTx;
    private final TransactionTemplate intranetTx;

    public DemoDataSeeder(
            CustomerAppealRepository customerAppeals,
            StaffAppealRepository staffAppeals,
            @Qualifier("internetTransactionManager") PlatformTransactionManager internetTransactionManager,
            @Qualifier("intranetTransactionManager") PlatformTransactionManager intranetTransactionManager
    ) {
        this.customerAppeals = customerAppeals;
        this.staffAppeals = staffAppeals;
        this.internetTx = new TransactionTemplate(internetTransactionManager);
        this.intranetTx = new TransactionTemplate(intranetTransactionManager);
    }

    @Override
    public void run(String... args) {
        List<CustomerAppeal> publicAppeals = internetTx.execute(status -> List.of(
                saveCustomerAppeal("Ayu Lestari", "Parking fine dispute", "I was not parked in the restricted bay.", 10),
                saveCustomerAppeal("Bima Santoso", "Late payment penalty", "The payment portal was unavailable when I tried to pay.", 9),
                saveCustomerAppeal("Citra Wijaya", "Resident permit issue", "My permit was active but the fine was still issued.", 4),
                saveCustomerAppeal("Dewi Hartono", "Duplicate fine", "I received two fines for the same incident.", 2),
                saveCustomerAppeal("Eko Prasetyo", "Incorrect vehicle plate", "The plate number on the notice is not mine.", 1),
                saveCustomerAppeal("Farah Putri", "New unsynced appeal", "This appeal starts only in the public database.", 0)
        ));

        intranetTx.executeWithoutResult(status -> {
            seedStaffAppeal(publicAppeals.get(0), AppealStatus.AWAITING_CUSTOMER, "Please send a photo of the permit.", 8, null);
            seedStaffAppeal(publicAppeals.get(1), AppealStatus.CLOSED, "Penalty waived after checking payment logs.", 8, "closed manually after review");
            seedStaffAppeal(publicAppeals.get(2), AppealStatus.AWAITING_CUSTOMER, "Please confirm the permit reference number.", 3, null);
            seedStaffAppeal(publicAppeals.get(3), AppealStatus.OPEN, null, null, null);
            seedStaffAppeal(publicAppeals.get(4), AppealStatus.OPEN, null, null, null);
        });
    }

    private CustomerAppeal saveCustomerAppeal(String customerName, String subject, String message, long daysAgo) {
        CustomerAppeal appeal = new CustomerAppeal();
        appeal.setCustomerName(customerName);
        appeal.setSubject(subject);
        appeal.setMessage(message);
        appeal.setSubmittedAt(Instant.now().minus(daysAgo, ChronoUnit.DAYS));
        return customerAppeals.save(appeal);
    }

    private void seedStaffAppeal(
            CustomerAppeal customerAppeal,
            AppealStatus status,
            String officerResponse,
            Integer respondedDaysAgo,
            String closeReason
    ) {
        StaffAppeal appeal = new StaffAppeal();
        appeal.setId(customerAppeal.getId());
        appeal.setCustomerName(customerAppeal.getCustomerName());
        appeal.setSubject(customerAppeal.getSubject());
        appeal.setMessage(customerAppeal.getMessage());
        appeal.setSubmittedAt(customerAppeal.getSubmittedAt());
        appeal.setStatus(status);
        appeal.setOfficerResponse(officerResponse);

        Instant lastUpdated = customerAppeal.getSubmittedAt();
        if (respondedDaysAgo != null) {
            Instant respondedAt = Instant.now().minus(respondedDaysAgo, ChronoUnit.DAYS);
            appeal.setRespondedAt(respondedAt);
            lastUpdated = respondedAt;
        }
        if (status == AppealStatus.CLOSED) {
            Instant closedAt = Instant.now().minus(6, ChronoUnit.DAYS);
            appeal.setClosedAt(closedAt);
            appeal.setCloseReason(closeReason);
            lastUpdated = closedAt;
        }
        appeal.setLastUpdatedAt(lastUpdated);
        staffAppeals.save(appeal);
    }
}
