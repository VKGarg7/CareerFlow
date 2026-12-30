package com.careerflow.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);

    interface AccountAccess {
        String getEmail();
        Role getRole();
        Boolean getActive();
    }

    interface LoginAccount extends AccountAccess {
        Long getId();
        String getPassword();
    }

    // Do not hydrate the profile, JSON fields or cover letter during authentication.
    @Query("""
            select u.id as id, u.email as email, u.password as password, u.role as role, u.active as active
            from User u where u.email = :email
            """)
    Optional<LoginAccount> findLoginAccount(@Param("email") String email);

    @Query("select u.email as email, u.role as role, u.active as active from User u where u.email = :email")
    Optional<AccountAccess> findAccountAccess(@Param("email") String email);

    boolean existsByRole(Role role);
    long countByActiveTrue();

    Page<User> findAllBy(Pageable pageable);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.resumes WHERE u.email = :email")
    Optional<User> findByEmailWithResumes(@Param("email") String email);

    @Modifying
    @Query(value = "UPDATE users SET role = 'USER' WHERE role IS NULL", nativeQuery = true)
    void backfillNullRoles();

    @Modifying
    @Query(value = "UPDATE users SET active = true WHERE active IS NULL", nativeQuery = true)
    void backfillNullActive();

    @Query("""
            SELECT u FROM User u
            WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(u.lastName)  LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(u.email)     LIKE LOWER(CONCAT('%', :q, '%'))
            """)
    Page<User> search(@Param("q") String q, Pageable pageable);
}
