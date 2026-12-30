package com.careerflow.workspace;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface WorkspaceRepository extends JpaRepository<Workspace, Long> {
    @Modifying
    @Query(value = """
            INSERT INTO workspaces (user_id, name, status, is_default, stale_application_threshold_days, created_at, updated_at)
            SELECT u.id, 'Default', 'ACTIVE', true, 14, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
            FROM users u
            WHERE NOT EXISTS (
                SELECT 1 FROM workspaces w WHERE w.user_id = u.id AND w.is_default = true AND w.deleted_at IS NULL
            )
            """, nativeQuery = true)
    int insertMissingDefaults();

    Page<Workspace> findAllByUserId(Long userId, Pageable pageable);
    Page<Workspace> findAllByUserIdAndNameContainingIgnoreCase(Long userId, String name, Pageable pageable);
    Page<Workspace> findAllByUserIdAndStatus(Long userId, WorkspaceStatus status, Pageable pageable);
    Page<Workspace> findAllByUserIdAndStatusAndNameContainingIgnoreCase(Long userId, WorkspaceStatus status, String name, Pageable pageable);
    Optional<Workspace> findByIdAndUserId(Long id, Long userId);
    boolean existsByIdAndUserId(Long id, Long userId);
    boolean existsByUserIdAndNameIgnoreCase(Long userId, String name);
    boolean existsByUserIdAndNameIgnoreCaseAndIdNot(Long userId, String name, Long excludeId);

    long countByUserId(Long userId);

    Optional<Workspace> findByUserIdAndIsDefaultTrue(Long userId);
}
