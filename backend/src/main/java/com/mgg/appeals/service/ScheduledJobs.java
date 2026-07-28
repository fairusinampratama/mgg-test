package com.mgg.appeals.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledJobs {
    private final AppealService appealService;

    public ScheduledJobs(AppealService appealService) {
        this.appealService = appealService;
    }

    @Scheduled(cron = "${app.scheduling.sync-cron}")
    public void syncNewAppeals() {
        appealService.syncNewAppeals();
    }

    @Scheduled(cron = "${app.scheduling.auto-close-cron}")
    public void autoCloseOldAwaitingAppeals() {
        appealService.autoCloseOldAwaitingAppeals();
    }
}
