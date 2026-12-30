package com.careerflow.config;

import com.careerflow.company.Company;
import com.careerflow.company.CompanyRepository;
import com.careerflow.user.User;
import com.careerflow.user.UserRepository;
import com.careerflow.workspace.Workspace;
import com.careerflow.workspace.WorkspaceRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.jpa.properties.hibernate.generate_statistics=true",
        "logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=OFF"
})
@ActiveProfiles("test")
class WorkspaceBackfillTest {
    @Autowired UserRepository users;
    @Autowired WorkspaceRepository workspaces;
    @Autowired CompanyRepository companies;
    @Autowired WorkspaceBackfillRunner runner;
    @Autowired EntityManagerFactory factory;

    @Test
    void backfillIsIdempotentAndKeepsEachUsersRecordsInTheirOwnWorkspace() {
        var first = users.save(User.builder().email("first@example.org").firstName("First").build());
        var second = users.save(User.builder().email("second@example.org").firstName("Second").build());
        var custom = workspaces.save(Workspace.builder().name("Custom").user(first).build());
        var existing = workspaces.save(Workspace.builder().name("Existing").user(second).isDefault(true).build());
        companies.save(Company.builder().name("Unassigned").user(first).build());
        companies.save(Company.builder().name("Assigned").user(first).workspace(custom).build());
        companies.save(Company.builder().name("Another").user(second).build());
        var stats = factory.unwrap(SessionFactory.class).getStatistics();
        for (int i = 0; i < 2; i++) {
            stats.clear();
            runner.run();
            assertThat(stats.getPrepareStatementCount()).isEqualTo(5);
            assertThat(stats.getEntityLoadCount()).isZero();
            var created = workspaces.findByUserIdAndIsDefaultTrue(first.getId()).orElseThrow();
            assertThat(workspaces.countByUserId(first.getId())).isEqualTo(2);
            assertThat(workspaces.countByUserId(second.getId())).isEqualTo(1);
            assertThat(companies.countByUserIdAndWorkspaceId(first.getId(), created.getId())).isOne();
            assertThat(companies.countByUserIdAndWorkspaceId(first.getId(), custom.getId())).isOne();
            assertThat(companies.countByUserIdAndWorkspaceId(second.getId(), existing.getId())).isOne();
        }
    }
}
