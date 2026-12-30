package cz.zakharchenkoartem.revgate.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import cz.zakharchenkoartem.revgate.models.User;
import cz.zakharchenkoartem.revgate.models.UserRole;
import cz.zakharchenkoartem.revgate.models.UserState;
import jakarta.persistence.LockModeType;

public interface UserRepository extends JpaRepository<User, Long> {

        Optional<User> findByGithubId(Long githubId);

        Page<User> findByLoginContainingIgnoreCaseAndStateIn(String search, Collection<UserState> states,
                        Pageable pageable);

        /** Locks the matching users until the transaction ends. */
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        List<User> findByRoleAndStateOrderById(UserRole role, UserState state);

        /**
         * Invalidates all session cookies of the user; returns 0 if the given version
         * is outdated.
         */
        @Modifying
        @Query("""
                        update User u set u.sessionVersion = u.sessionVersion + 1
                        where u.id = :userId and u.sessionVersion = :currentVersion""")
        int endSessions(Long userId, int currentVersion);
}
