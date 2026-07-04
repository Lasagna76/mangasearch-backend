package mangadex.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sync_status")
public class SyncStatus {

    @Id
    private Integer id;

    @Column(name = "last_sync_at", nullable = false)
    private LocalDateTime lastSyncAt;

    public SyncStatus() {
    }

    public SyncStatus(Integer id, LocalDateTime lastSyncAt) {
        this.id = id;
        this.lastSyncAt = lastSyncAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDateTime getLastSyncAt() {
        return lastSyncAt;
    }

    public void setLastSyncAt(LocalDateTime lastSyncAt) {
        this.lastSyncAt = lastSyncAt;
    }
}