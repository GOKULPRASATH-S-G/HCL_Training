package com.petportal.vaccination;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Runs the reminder sweep on a cron schedule (default 08:00 UTC daily). */
@Component
public class VaccinationReminderJob {

    private final VaccinationReminderService reminderService;

    public VaccinationReminderJob(VaccinationReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @Scheduled(cron = "${app.reminders.cron:0 0 8 * * *}", zone = "UTC")
    public void dispatch() {
        reminderService.sendDueReminders();
    }
}
