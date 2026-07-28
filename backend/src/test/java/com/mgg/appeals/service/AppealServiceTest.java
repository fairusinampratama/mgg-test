package com.mgg.appeals.service;

import com.mgg.appeals.internet.CustomerAppeal;
import com.mgg.appeals.internet.CustomerAppealRepository;
import com.mgg.appeals.intranet.AppealStatus;
import com.mgg.appeals.intranet.StaffAppeal;
import com.mgg.appeals.intranet.StaffAppealRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppealServiceTest {
    @Mock
    private CustomerAppealRepository customerAppeals;

    @Mock
    private StaffAppealRepository staffAppeals;

    @Test
    void syncNewAppealsCopiesOnlyAppealsMissingFromStaffWorkflow() {
        CustomerAppeal alreadySynced = customerAppeal(1L, "Existing Customer");
        CustomerAppeal newAppeal = customerAppeal(2L, "New Customer");
        AppealService service = new AppealService(customerAppeals, staffAppeals, 7);

        when(customerAppeals.findAll()).thenReturn(List.of(alreadySynced, newAppeal));
        when(staffAppeals.existsById(1L)).thenReturn(true);
        when(staffAppeals.existsById(2L)).thenReturn(false);

        int copied = service.syncNewAppeals();

        ArgumentCaptor<StaffAppeal> captor = ArgumentCaptor.forClass(StaffAppeal.class);
        verify(staffAppeals).save(captor.capture());

        StaffAppeal copiedAppeal = captor.getValue();
        assertThat(copied).isEqualTo(1);
        assertThat(copiedAppeal.getId()).isEqualTo(2L);
        assertThat(copiedAppeal.getCustomerName()).isEqualTo("New Customer");
        assertThat(copiedAppeal.getStatus()).isEqualTo(AppealStatus.OPEN);
        assertThat(copiedAppeal.getLastUpdatedAt()).isEqualTo(newAppeal.getSubmittedAt());
    }

    @Test
    void autoCloseOnlyClosesOldAppealsAwaitingCustomerResponse() {
        StaffAppeal staleAwaitingAppeal = staffAppeal(10L, AppealStatus.AWAITING_CUSTOMER);
        AppealService service = new AppealService(customerAppeals, staffAppeals, 7);

        when(staffAppeals.findByStatusAndRespondedAtBefore(eq(AppealStatus.AWAITING_CUSTOMER), any(Instant.class)))
                .thenReturn(List.of(staleAwaitingAppeal));

        int closed = service.autoCloseOldAwaitingAppeals();

        assertThat(closed).isEqualTo(1);
        assertThat(staleAwaitingAppeal.getStatus()).isEqualTo(AppealStatus.CLOSED);
        assertThat(staleAwaitingAppeal.getClosedAt()).isNotNull();
        assertThat(staleAwaitingAppeal.getLastUpdatedAt()).isEqualTo(staleAwaitingAppeal.getClosedAt());
        assertThat(staleAwaitingAppeal.getCloseReason()).isEqualTo("auto-closed: no customer reply");

        verify(staffAppeals).save(staleAwaitingAppeal);
        verify(staffAppeals, never()).findByStatusAndRespondedAtBefore(eq(AppealStatus.OPEN), any());
    }

    private CustomerAppeal customerAppeal(Long id, String customerName) {
        CustomerAppeal appeal = new CustomerAppeal();
        appeal.setId(id);
        appeal.setCustomerName(customerName);
        appeal.setSubject("Fine dispute");
        appeal.setMessage("Please review this fine.");
        appeal.setSubmittedAt(Instant.parse("2026-07-28T09:00:00Z"));
        return appeal;
    }

    private StaffAppeal staffAppeal(Long id, AppealStatus status) {
        StaffAppeal appeal = new StaffAppeal();
        appeal.setId(id);
        appeal.setCustomerName("Test Customer");
        appeal.setSubject("Fine dispute");
        appeal.setMessage("Please review this fine.");
        appeal.setStatus(status);
        appeal.setRespondedAt(Instant.parse("2026-07-20T09:00:00Z"));
        appeal.setLastUpdatedAt(appeal.getRespondedAt());
        return appeal;
    }
}
