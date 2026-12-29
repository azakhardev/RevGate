package cz.zakharchenkoartem.revgate.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import cz.zakharchenkoartem.revgate.models.GitHubToken;
import jakarta.persistence.LockModeType;

public interface GitHubTokenRepository extends JpaRepository<GitHubToken, Long> {

    /** Other transactions asking for the same token wait until this one ends. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from GitHubToken t where t.userId = :userId")
    Optional<GitHubToken> findForUpdate(Long userId);
}
