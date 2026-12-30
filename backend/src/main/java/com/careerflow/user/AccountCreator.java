package com.careerflow.user;

import com.careerflow.workspace.Workspace;
import com.careerflow.workspace.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountCreator {
    private final UserRepository users;
    private final WorkspaceRepository workspaces;

    /** The first login must have a workspace even before the next server restart. */
    @Transactional
    public User create(User account) {
        User saved = users.save(account);
        workspaces.save(Workspace.builder().user(saved).name("Default").isDefault(true).build());
        return saved;
    }
}
