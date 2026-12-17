package com.petportal.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.petportal.model.Vaccination;
import com.petportal.repository.VaccinationRepository;

/** FR7 / NFR-P3: finds vaccinations due soon and marks them as reminded. */
@Service
public class VaccinationReminderService {

    private static final Logger log = LoggerFactory.getLogger(VaccinationReminderService.class);

    private final VaccinationRepository vaccinationRepository;
    private final Clock clock;
    private final int lookaheadDays;

    public VaccinationReminderService(VaccinationRepository vaccinationRepository, Clock clock,
            @Value("${app.reminders.lookahead-days:7}") int lookaheadDays) {
        this.vaccinationRepository = vaccinationRepository;
        this.clock = clock;
        this.lookaheadDays = lookaheadDays;
    }

    @Transactional
    public int sendDueReminders() {
        LocalDate today = LocalDate.now(clock);
        Instant now = clock.instant();
        List<Vaccination> due = vaccinationRepository
                .findByNextDueOnBetweenAndReminderSentAtIsNull(today, today.plusDays(lookaheadDays));
        due.forEach(vaccination -> vaccination.markReminderSent(now));
        // Stub for the notification channel (email/SMS). Only IDs are logged, never
        // owner contact details.
        log.info("Vaccination reminders dispatched for ids={}",
                due.stream().map(Vaccination::getId).toList());
        return due.size();
    }
}
