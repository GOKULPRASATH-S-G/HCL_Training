package com.petportal.report;

import com.petportal.adoption.AdoptionApplicationRepository;
import com.petportal.adoption.AdoptionApplicationRepository.ApplicationRow;
import com.petportal.adoption.ApplicationStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** FR8: adoption statistics, computed with Streams and Collectors. */
@Service
public class ReportService {

    private static final int MONEY_SCALE = 2;

    private final AdoptionApplicationRepository applicationRepository;

    public ReportService(AdoptionApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public AdoptionSummary summary() {
        List<ApplicationRow> rows = applicationRepository.findApplicationRows();

        Map<String, Long> byStatus = rows.stream()
                .collect(Collectors.groupingBy(row -> row.getStatus().name(), TreeMap::new, Collectors.counting()));

        List<ApplicationRow> approved = rows.stream()
                .filter(row -> row.getStatus() == ApplicationStatus.APPROVED)
                .toList();

        Map<String, Long> approvalsByShelter = approved.stream()
                .collect(Collectors.groupingBy(ApplicationRow::getShelterName, TreeMap::new, Collectors.counting()));

        BigDecimal fees = approved.stream()
                .map(ApplicationRow::getFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        return new AdoptionSummary(rows.size(), byStatus, approvalsByShelter, fees);
    }
}
