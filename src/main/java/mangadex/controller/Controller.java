package mangadex.controller;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import mangadex.DTO.frontend.GenereFrontendDTO;
import mangadex.DTO.frontend.MangaSearchRequest;
import mangadex.DTO.frontend.MangadexDTO;
import mangadex.DTO.frontend.PagedResponse;
import mangadex.DTO.frontend.ReportRequest;
import mangadex.service.DataBaseService;
import mangadex.service.MService;
import mangadex.service.SyncSchedulerService;

@RestController
@RequestMapping("/mangasearch")
public class Controller {

	private final SyncSchedulerService syncSchedulerService;
	private final DataBaseService dataBaseService;
	private final MService mService;

	public Controller(SyncSchedulerService syncSchedulerService, DataBaseService dataBaseService,MService mService) {
		this.syncSchedulerService = syncSchedulerService;
		this.dataBaseService = dataBaseService;
		this.mService = mService;
	}

	@GetMapping("/manga/latest")
	public ResponseEntity<List<MangadexDTO>> getLatestManga(@RequestParam(defaultValue = "12") Integer limit,
			@RequestParam(required = false) String genere) {

		return ResponseEntity.ok(dataBaseService.getLatestManga(limit, genere));
	}
	
	@GetMapping("/generi")
	public ResponseEntity<List<GenereFrontendDTO>> getGeneri() {

		return ResponseEntity.ok(dataBaseService.getAllGenres());
	}

	@PostMapping("/search")
	public ResponseEntity<PagedResponse<MangadexDTO>> searchQueryDsl(@RequestBody MangaSearchRequest request,
			Pageable pageable) {

		Page<MangadexDTO> result = dataBaseService.search(request, pageable);

		return ResponseEntity.ok(new PagedResponse<>(result.getContent(), result.getNumber(), result.getTotalPages(),
				result.getTotalElements()));
	}
	
	@PostMapping("/reports")
    public ResponseEntity<Void > submit(@Valid @RequestBody ReportRequest request) {
		mService.save(request);
        return ResponseEntity.ok().build();
    }

	@PostMapping("/sync")
	public ResponseEntity<String> sync() {

		syncSchedulerService.sync();
		
		return ResponseEntity.accepted().body("Sincronizzazione completata");
	}

}
