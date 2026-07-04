package mangadex.service;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import mangadex.entity.Genere;
import mangadex.entity.Manga;
import mangadex.mapper.MapperManga;
import mangadex.repository.GenereRepository;
import mangadex.repository.MangaRepository;
import mangadex.repository.ReportRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mangadex.DTO.frontend.ReportRequest;
import mangadex.DTO.request.MangaDTO;
import mangadex.DTO.request.RelationshipDTO;
import mangadex.DTO.request.RootDTO;
import mangadex.DTO.response.GenereDTO;
import mangadex.DTO.response.MangaResponseDTO;
import mangadex.configuration.StatisticInfo;

@Service
public class MService {

	@Value("${manga.url}")
	String urlManga;

	@Value("${manga.statistics.url}")
	String urlStatistics;

	@Autowired
	private ApplicationContext context;
	@PersistenceContext
	private EntityManager entityManager;
	private final ObjectMapper objectMapper;
	private final HttpClient client;
	private static long lastCallTime = 0;
	private static final long DELAY_MS = 200;
	private final MangaRepository mangaRepository;
	private final GenereRepository genereRepository;
	private final MapperManga mapper;
	private static final Logger log = LoggerFactory.getLogger(MService.class);
	private final ReportRepository repository;


	public MService(ObjectMapper objectMapper, HttpClient client, MangaRepository mangaRepository, MapperManga mapper,
			GenereRepository genereRepository, ReportRepository repository) {
		this.objectMapper = objectMapper;
		this.client = client;
		this.mangaRepository = mangaRepository;
		this.mapper = mapper;
		this.genereRepository = genereRepository;
		this.repository = repository;

	}

	private MService getSelf() {
		return context.getBean(MService.class);
	}

	public void initialImport() {

		log.info("[INITIAL] Avvio import iniziale");
		int offset = 0;
		int totale = 0;
		int erroriConsecutivi = 0;
		int MAX_ERRORI = 3;
		String currentMangaId = "N/A";

		UriComponentsBuilder url = UriComponentsBuilder.fromUri(URI.create(urlManga)).queryParam("status[]", "completed")
				.queryParam("availableTranslatedLanguage[]", "en").queryParam("order[latestUploadedChapter]", "desc")
				.queryParam("includes[]", "cover_art").queryParam("limit", 100);

		RootDTO response = null;

		do {

			UriComponentsBuilder pagedUrl = url.cloneBuilder().queryParam("offset", offset);

			List<MangaResponseDTO> mangaList = new ArrayList<>();
			List<MangaDTO> mangaListFiltred = new ArrayList<>();

			try {

				JsonNode jsonResponse = callApi(pagedUrl.build().toUriString());

				response = objectMapper.treeToValue(jsonResponse, RootDTO.class);

				for (MangaDTO manga : response.getData()) {

					currentMangaId = manga.getId();

					boolean isOneshot = manga.getAttributes().getTags().stream()
							.flatMap(tag -> tag.getAttributes().getName().values().stream())
							.anyMatch(name -> "Oneshot".equalsIgnoreCase(name));

					if (isOneshot) {
						manga.setPublishAt(manga.getAttributes().getCreatedAt());
						mangaListFiltred.add(manga);
					} else {
						if (isFullyTranslatedEnglish(manga)) {
							mangaListFiltred.add(manga);
						}
					}
				}

				Map<String, StatisticInfo> statisticsMap = loadStatistics(mangaListFiltred);

				for (MangaDTO manga : mangaListFiltred) {

					MangaResponseDTO mangaResponse = new MangaResponseDTO();

					List<GenereDTO> generi = manga.getAttributes().getTags().stream().map(tag -> {
						GenereDTO genere = new GenereDTO();
						genere.setGenere(tag.getAttributes().getName().get("en"));
						genere.setCategoria(tag.getAttributes().getGroup());
						return genere;
					}).toList();

					mangaResponse.setId(manga.getId());
					mangaResponse.setTitle(manga.getAttributes().getTitleEn());
					mangaResponse.setGeneri(generi);
					mangaResponse.setDescription(manga.getAttributes().getDescription());
					mangaResponse.setCopertina(extractCover(manga));
					mangaResponse.setLink(manga.getMangadexUrl());
					mangaResponse.setAnnoPubblicazione(manga.getAttributes().getYear());
					mangaResponse.setOriginalLanguage(manga.getAttributes().getOriginalLanguage());
					mangaResponse.setPublishAt(manga.getPublishAt());

					StatisticInfo stats = statisticsMap.get(manga.getId());

					if (stats != null) {

						mangaResponse.setBayesianRating(stats.getBayesianRating());

						mangaResponse.setFollowersCount(stats.getFollowersCount());
					} else {

						mangaResponse.setBayesianRating(BigDecimal.ZERO);

						mangaResponse.setFollowersCount(0);
					}

					mangaList.add(mangaResponse);
				}

				currentMangaId = "saveDB";
				getSelf().SaveDB(mangaList);
				totale += mangaList.size();
				currentMangaId = "N/A";
				erroriConsecutivi = 0;

			} catch (HttpClientErrorException e) {
				log.error("[INITIAL] Errore API durante manga={}: status={} message={}", currentMangaId,
						e.getStatusCode(), e.getMessage());
				break;

			} catch (DataAccessException e) {
				log.error("[INITIAL] Errore DB durante manga={}: {}", currentMangaId, e.getMessage(), e);
				break;

			} catch (Exception e) {
				erroriConsecutivi++;
				log.warn("[INITIAL] Errore manga={} ({}/{}): {}", currentMangaId, erroriConsecutivi, MAX_ERRORI,
						e.getMessage());

				if (erroriConsecutivi >= MAX_ERRORI) {
					log.error("[INITIAL] Troppi errori consecutivi — ultimo manga={}", currentMangaId);
					break;
				}
			}
			offset += 100;
		} while (response != null && response.getData() != null && !response.getData().isEmpty());

		log.info("[INITIAL] Completato — {} manga importati", totale);
	}

	public void incrementalImport(String updatedAtSince) {

		log.info("[INCREMENTAL] Avvio import incrementale da {}", updatedAtSince);
		int offset = 0;
		int totale = 0;
		int erroriConsecutivi = 0;
		int MAX_ERRORI = 3;
		String currentMangaId = "N/A";

		UriComponentsBuilder url = UriComponentsBuilder.fromUri(URI.create(urlManga)).queryParam("status[]", "completed")
				.queryParam("availableTranslatedLanguage[]", "en").queryParam("order[latestUploadedChapter]", "desc")
				.queryParam("updatedAtSince", updatedAtSince).queryParam("includes[]", "cover_art")
				.queryParam("limit", 100);

		RootDTO response = null;

		do {

			UriComponentsBuilder pagedUrl = url.cloneBuilder().queryParam("offset", offset);

			List<MangaResponseDTO> mangaList = new ArrayList<>();
			List<MangaDTO> mangaListFiltred = new ArrayList<>();

			try {

				JsonNode jsonResponse = callApi(pagedUrl.build().toUriString());

				response = objectMapper.treeToValue(jsonResponse, RootDTO.class);

				for (MangaDTO manga : response.getData()) {

					currentMangaId = manga.getId();

					boolean isOneshot = manga.getAttributes().getTags().stream()
							.flatMap(tag -> tag.getAttributes().getName().values().stream())
							.anyMatch(name -> "Oneshot".equalsIgnoreCase(name));

					if (isOneshot) {
						manga.setPublishAt(manga.getAttributes().getCreatedAt());
						mangaListFiltred.add(manga);
					} else {
						if (isFullyTranslatedEnglish(manga)) {
							mangaListFiltred.add(manga);
						}
					}
				}

				Map<String, StatisticInfo> statisticsMap = loadStatistics(mangaListFiltred);

				for (MangaDTO manga : mangaListFiltred) {

					MangaResponseDTO mangaResponse = new MangaResponseDTO();

					List<GenereDTO> generi = manga.getAttributes().getTags().stream().map(tag -> {
						GenereDTO genere = new GenereDTO();
						genere.setGenere(tag.getAttributes().getName().get("en"));
						genere.setCategoria(tag.getAttributes().getGroup());
						return genere;
					}).toList();

					mangaResponse.setId(manga.getId());
					mangaResponse.setTitle(manga.getAttributes().getTitleEn());
					mangaResponse.setGeneri(generi);
					mangaResponse.setDescription(manga.getAttributes().getDescription());
					mangaResponse.setCopertina(extractCover(manga));
					mangaResponse.setLink(manga.getMangadexUrl());
					mangaResponse.setAnnoPubblicazione(manga.getAttributes().getYear());
					mangaResponse.setOriginalLanguage(manga.getAttributes().getOriginalLanguage());
					mangaResponse.setPublishAt(manga.getPublishAt());

					StatisticInfo stats = statisticsMap.get(manga.getId());

					if (stats != null) {

						mangaResponse.setBayesianRating(stats.getBayesianRating());

						mangaResponse.setFollowersCount(stats.getFollowersCount());
					} else {

						mangaResponse.setBayesianRating(BigDecimal.ZERO);

						mangaResponse.setFollowersCount(0);
					}

					mangaList.add(mangaResponse);
				}

				currentMangaId = "saveDB";
				getSelf().SaveDB(mangaList);
				totale += mangaList.size();
				currentMangaId = "N/A";
				erroriConsecutivi = 0;

			} catch (HttpClientErrorException e) {
				log.error("[INCREMENTAL] Errore API durante manga={}: status={} message={}", currentMangaId,
						e.getStatusCode(), e.getMessage());
				break;

			} catch (DataAccessException e) {
				log.error("[INCREMENTAL] Errore DB durante manga={}: {}", currentMangaId, e.getMessage(), e);
				break;

			} catch (Exception e) {
				erroriConsecutivi++;
				log.warn("[INCREMENTAL] Errore manga={} ({}/{}): {}", currentMangaId, erroriConsecutivi, MAX_ERRORI,
						e.getMessage());

				if (erroriConsecutivi >= MAX_ERRORI) {
					log.error("[INCREMENTAL] Troppi errori consecutivi — ultimo manga={}", currentMangaId);
					break;
				}
			}
			offset += 100;

		} while (response != null && response.getData() != null && !response.getData().isEmpty());
		log.info("[INCREMENTAL] Completato — {} manga importati", totale);
	}

	@Transactional
	public void SaveDB(List<MangaResponseDTO> mangaList) {

		if (mangaList == null || mangaList.isEmpty())
			return;

		List<GenereDTO> tuttiIGeneri = mangaList.stream().flatMap(manga -> manga.getGeneri().stream()).distinct()
				.toList();

		List<String> tuttiIGeneriNomi = tuttiIGeneri.stream().map(GenereDTO::getGenere).distinct().toList();

		Map<String, Genere> generiEsistenti = genereRepository.findByGenereIn(tuttiIGeneriNomi).stream()
				.collect(Collectors.toMap(Genere::getGenere, Function.identity()));

		List<Genere> nuoviGeneri = tuttiIGeneri.stream().filter(dto -> !generiEsistenti.containsKey(dto.getGenere()))
				.map(dto -> {

					Genere g = new Genere();

					g.setGenere(dto.getGenere());
					g.setCategoria(dto.getCategoria());

					return g;

				}).toList();

		if (!nuoviGeneri.isEmpty()) {
			genereRepository.saveAll(nuoviGeneri);
			nuoviGeneri.forEach(g -> generiEsistenti.put(g.getGenere(), g));
		}

		List<String> ids = mangaList.stream().map(MangaResponseDTO::getId).filter(Objects::nonNull).toList();

		Map<String, Manga> existingByIds = mangaRepository.findByIdIn(ids).stream()
				.collect(Collectors.toMap(Manga::getId, Function.identity()));

		List<Manga> toSave = new ArrayList<>();

		for (MangaResponseDTO dto : mangaList) {

			Set<Genere> generi = dto.getGeneri().stream().map(g -> generiEsistenti.get(g.getGenere()))
					.filter(Objects::nonNull).collect(Collectors.toSet());

			if (existingByIds.containsKey(dto.getId())) {
				Manga existing = existingByIds.get(dto.getId());
				aggiornaManga(existing, dto, generi);
				toSave.add(existing);
			} else {
				Manga nuovo = mapper.toMangaEntity(dto);
				nuovo.setGeneri(generi);
				toSave.add(nuovo);
			}
		}

		mangaRepository.saveAll(toSave);
		entityManager.flush();
		entityManager.clear();
	}

	private void aggiornaManga(Manga existing, MangaResponseDTO dto, Set<Genere> generi) {

		existing.setTitle(dto.getTitle());
		existing.setDescrizione(dto.getDescription());
		existing.setCopertina(dto.getCopertina());
		existing.setLink(dto.getLink());
		existing.setAnnoPubblicazione(dto.getAnnoPubblicazione());
		existing.setOriginalLanguage(dto.getOriginalLanguage());
		existing.setLastChapterDate(OffsetDateTime.parse(dto.getPublishAt()).toLocalDateTime());
		existing.setGeneri(generi);
		existing.setBayesianRating(dto.getBayesianRating());
		existing.setFollowersCount(dto.getFollowersCount());
	}

	private boolean isFullyTranslatedEnglish(MangaDTO manga) {
		
		try {
			String url = UriComponentsBuilder.fromUri(URI.create(urlManga + "/" + manga.getId() + "/feed"))
					.queryParam("translatedLanguage[]", "en").queryParam("order[chapter]", "desc")
					.queryParam("limit", 1).build().toUriString();

			JsonNode response = callApi(url);

			String lastChapterManga = manga.getAttributes().getLastChapter();

			if (lastChapterManga == null || lastChapterManga.isEmpty()) {
				return false;
			}

			String chapterFeed = response.path("data").path(0).path("attributes").path("chapter").asText();
			String publishAtFeed = response.path("data").path(0).path("attributes").path("publishAt").asText();

			Double capitoloIngleseDalFeed = estraiNumeroCapitolo(chapterFeed);
			Double totaleCapitoliManga = estraiNumeroCapitolo(lastChapterManga);

			if (capitoloIngleseDalFeed == null || totaleCapitoliManga == null) {
				return false;
			}

			if (capitoloIngleseDalFeed >= totaleCapitoliManga) {
				manga.setPublishAt(publishAtFeed);
				return true;
			}

			return false;

		} catch (Exception e) {
			e.printStackTrace();
			System.err.println(
					"CRASH SUL MANGA ID: " + manga.getId() + " | Titolo: " + manga.getAttributes().getTitleEn());
			return false;
		}
	}

	private JsonNode callApi(String url) {

		long timeSinceLastCall = System.currentTimeMillis() - lastCallTime;

		if (timeSinceLastCall < DELAY_MS) {
			try {
				Thread.sleep(DELAY_MS - timeSinceLastCall);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}

		lastCallTime = System.currentTimeMillis();

		try {

			HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("User-Agent", "UselessApp/0.1")
					.header("Accept", "application/json").GET().build();

			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

			return objectMapper.readTree(response.body());

		} catch (Exception e) {
			System.err.println("Errore API: " + e.getMessage());
			e.printStackTrace();
			return null;
		}
	}

	private String extractCover(MangaDTO manga) {
		if (manga.getRelationships() == null)
			return null;

		return manga.getRelationships().stream().filter(rel -> "cover_art".equals(rel.getType()))
				.filter(rel -> rel.getAttributes() != null && rel.getAttributes().getFileName() != null)
				.map((RelationshipDTO rel) -> "https://uploads.mangadex.org/covers/" + manga.getId() + "/"
						+ rel.getAttributes().getFileName())
				.findFirst().orElse(null);
	}

	private Map<String, StatisticInfo> loadStatistics(List<MangaDTO> mangaList) {

		Map<String, StatisticInfo> result = new HashMap<>();

		try {

			UriComponentsBuilder url = UriComponentsBuilder.fromUri(URI.create(urlStatistics));

			for (MangaDTO manga : mangaList) {
				url.queryParam("manga[]", manga.getId());
			}

			JsonNode response = callApi(url.build().toUriString());

			if (response == null || !response.has("statistics")) {
				return result;
			}

			JsonNode statistics = response.get("statistics");

			Iterator<String> ids = statistics.fieldNames();

			while (ids.hasNext()) {

				String mangaId = ids.next();

				JsonNode statNode = statistics.get(mangaId);

				StatisticInfo info = new StatisticInfo();

				info.setFollowersCount(statNode.path("follows").asInt(0));

				if (statNode.has("rating") && statNode.get("rating").has("bayesian")) {

					info.setBayesianRating(statNode.get("rating").get("bayesian").decimalValue());

				} else {

					info.setBayesianRating(BigDecimal.ZERO);
				}

				result.put(mangaId, info);
			}

		} catch (Exception e) {

			System.err.println("Errore statistiche: " + e.getMessage());
			e.printStackTrace();
		}

		return result;
	}

	private Double estraiNumeroCapitolo(String capitoloStr) {

		if (capitoloStr == null || capitoloStr.isBlank()) {
			return null;
		}

		String pulito = capitoloStr.replaceAll("[^0-9.]", "");

		if (pulito.isEmpty() || pulito.equals(".")) {
			return null;
		}

		try {
			return Double.parseDouble(pulito);
		} catch (NumberFormatException e) {
			return null;
		}
	}
	
	public void save(ReportRequest request) {
		
		repository.save(mapper.toReportEntity(request));
    }

}
