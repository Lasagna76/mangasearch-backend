package mangadex.service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import mangadex.entity.SyncStatus;
import mangadex.repository.SyncStatusRepository;

@Service
public class SyncSchedulerService {

	private final MService mangaService;
	private final SyncStatusRepository syncStatusRepository;

	private static final int SYNC_ID = 1;
	private static final DateTimeFormatter API_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
	private static final Logger log = LoggerFactory.getLogger(SyncSchedulerService.class);

	public SyncSchedulerService(MService mangaService, SyncStatusRepository syncStatusRepository) {
		this.mangaService = mangaService;
		this.syncStatusRepository = syncStatusRepository;
	}

//	@Scheduled(cron = "0 0 3 * * *", zone = "UTC")
	public void sync() {

		log.info("[SYNC] Avvio sync");
		Optional<SyncStatus> syncStatus = syncStatusRepository.findById(SYNC_ID);

		try {
			if (syncStatus.isEmpty()) {
				log.info("[SYNC] Prima configurazione");
				mangaService.initialImport();

				SyncStatus status = new SyncStatus();
				status.setId(SYNC_ID);
				status.setLastSyncAt(LocalDateTime.now(ZoneOffset.UTC));
				syncStatusRepository.save(status);

			} else {
				LocalDateTime lastSync = syncStatus.get().getLastSyncAt().minusMinutes(10);

				String updatedAtSince = lastSync.format(API_FORMATTER);

				log.info("[SYNC] Sync incrementale da {}", lastSync);
				mangaService.incrementalImport(updatedAtSince);

				syncStatusRepository.updateLastSyncAt(SYNC_ID, LocalDateTime.now(ZoneOffset.UTC));

			}
			
			log.info("[SYNC] Completato");
			
		} catch (Exception e) {
			log.error("[SYNC] Errore durante la sincronizzazione: " + e.getMessage(), e);
		}
	}
}
