package cz.zakharchenkoartem.revgate.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import cz.zakharchenkoartem.revgate.models.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByGithubId(Long githubId);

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
