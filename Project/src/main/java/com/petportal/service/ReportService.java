package com.petportal.service;

import com.petportal.repository.AdoptionApplicationRepository;
import com.petportal.repository.AdoptionApplicationRepository.ApplicationRow;
import com.petportal.model.ApplicationStatus;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.petportal.dto.AdoptionSummary;

/** FR8: adoption statistics, computed with Streams and Collectors. */
@Service
public class ReportService {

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

        return new AdoptionSummary(rows.size(), byStatus, approvalsByShelter);
    }
}
