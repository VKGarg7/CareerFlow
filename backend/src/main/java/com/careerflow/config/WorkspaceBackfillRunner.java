package com.careerflow.config;

import com.careerflow.application.ApplicationRepository;
import com.careerflow.company.CompanyRepository;
import com.careerflow.contact.ContactRepository;
import com.careerflow.referral.ReferralRequestRepository;
import com.careerflow.workspace.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Component
@RequiredArgsConstructor
public class WorkspaceBackfillRunner implements CommandLineRunner {

    private final WorkspaceRepository workspaceRepository;
    private final CompanyRepository companyRepository;
    private final ApplicationRepository applicationRepository;
    private final ContactRepository contactRepository;
    private final ReferralRequestRepository referralRequestRepository;

    @Override
    @Transactional
    public void run(String... args) {
        long start = System.nanoTime();
        int created = workspaceRepository.insertMissingDefaults();
        int linked = companyRepository.backfillWorkspaceIds()
                + applicationRepository.backfillWorkspaceIds()
                + contactRepository.backfillWorkspaceIds()
                + referralRequestRepository.backfillWorkspaceIds();
        log.info("Workspace backfill: created={} linked={} elapsedMs={}",
                created, linked, (System.nanoTime() - start) / 1_000_000);
    }
}
