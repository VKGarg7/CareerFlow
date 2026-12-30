package com.careerflow.auth;

import com.careerflow.auth.dto.LoginRequest;
import com.careerflow.auth.dto.RegisterRequest;
import com.careerflow.workspace.WorkspaceRepository;
import com.careerflow.config.JwtUtil;
import com.careerflow.exception.BadRequestException;
import com.careerflow.audit.AuditLogRepository;
import com.careerflow.audit.AuditAction;
import com.careerflow.user.Role;
import com.careerflow.user.User;
import com.careerflow.user.UserRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "spring.jpa.properties.hibernate.generate_statistics=true",
        "logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=OFF"
})
@ActiveProfiles("test")
class LoginIntegrationTest {
    @Autowired AuthService auth;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwt;
    @Autowired EntityManagerFactory factory;
    @Autowired AuditLogRepository audit;
    @Autowired WorkspaceRepository workspaces;

    @Test
    void newAccountHasAWorkspaceBeforeTheFirstLogin() {
        RegisterRequest registration = new RegisterRequest();
        registration.setFirstName("First");
        registration.setEmail("registration@example.org");
        registration.setPassword("test-password");
        registration.setConfirmPassword("test-password");
        var account = auth.register(registration);
        assertThat(workspaces.findByUserIdAndIsDefaultTrue(account.getId())).isPresent();
    }

    @Test
    void repeatedLoginUsesOneLookupAndOneAuditInsertEachTime() {
        User user = users.save(User.builder().email("repeat@example.org").firstName("Test")
                .password(encoder.encode("test-password")).role(Role.ADMIN).build());
        LoginRequest request = new LoginRequest();
        request.setEmail("Repeat@example.org");
        request.setPassword("test-password");
        var statistics = factory.unwrap(SessionFactory.class).getStatistics();
        String previousToken = null;
        for (int attempt = 1; attempt <= 2; attempt++) {
            statistics.clear();
            long start = System.nanoTime();
            var response = auth.login(request);
            System.out.printf("Sign-in %d: %d ms, %d statements%n", attempt,
                    (System.nanoTime() - start) / 1_000_000, statistics.getPrepareStatementCount());
            assertThat(jwt.extractEmail(response.getToken())).isEqualTo("repeat@example.org");
            assertThat(response.getRole()).isEqualTo(Role.ADMIN);
            assertThat(response.getToken()).isNotEqualTo(previousToken);
            previousToken = response.getToken();
            assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
            assertThat(statistics.getEntityLoadCount()).isZero();
        }
        assertThat(audit.findAll()).filteredOn(row -> row.getUser().getId().equals(user.getId()))
                .hasSize(2).allSatisfy(row -> {
                    assertThat(row.getAction()).isEqualTo(AuditAction.USER_LOGIN);
                    assertThat(row.getActorEmail()).isEqualTo(user.getEmail());
                });
        request.setPassword("wrong");
        assertThatThrownBy(() -> auth.login(request)).isInstanceOf(BadRequestException.class);
        user.setActive(false);
        users.save(user);
        request.setPassword("test-password");
        assertThatThrownBy(() -> auth.login(request)).isInstanceOf(BadRequestException.class)
                .hasMessageContaining("deactivated");
    }
}
