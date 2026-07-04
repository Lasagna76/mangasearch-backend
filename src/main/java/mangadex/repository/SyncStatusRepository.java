package mangadex.repository;

import mangadex.entity.SyncStatus;

import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface SyncStatusRepository extends JpaRepository<SyncStatus, Integer> {
	
	@Modifying
    @Transactional
    @Query("UPDATE SyncStatus s SET s.lastSyncAt = :lastSyncAt WHERE s.id = :id")
    int updateLastSyncAt(@Param("id") Integer id, @Param("lastSyncAt") LocalDateTime lastSyncAt);
	
}