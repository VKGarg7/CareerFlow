package com.careerflow.config;

import com.careerflow.user.Role;
import com.careerflow.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        long start = System.nanoTime();
        var account = userRepository.findLoginAccount(email.toLowerCase());
        long lookupMs = (System.nanoTime() - start) / 1_000_000;
        if (lookupMs >= 200) log.info("Slow login account lookup: {} ms", lookupMs);
        return account.map(LoginPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    // Only token requests share cached account details. No password hash is cached.
    @Cacheable(value = CacheConfig.USER_DETAILS_CACHE, key = "#email", sync = true)
    public UserDetails loadForToken(String email) {
        return userRepository.findAccountAccess(email.toLowerCase())
                .map(user -> {
                    Role role = user.getRole() != null ? user.getRole() : Role.USER;
                    return org.springframework.security.core.userdetails.User
                            .withUsername(user.getEmail())
                            .password("")
                            .disabled(Boolean.FALSE.equals(user.getActive()))
                            .authorities("ROLE_" + role.name())
                            .build();
                })
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
