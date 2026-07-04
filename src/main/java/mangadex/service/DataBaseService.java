package mangadex.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.querydsl.core.types.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;

import mangadex.DTO.frontend.GenereFrontendDTO;
import mangadex.DTO.frontend.MangaSearchRequest;
import mangadex.DTO.frontend.MangadexDTO;
import mangadex.DTO.frontend.ReportRequest;
import mangadex.entity.Manga;
import mangadex.entity.QGenere;
import mangadex.entity.QManga;
import mangadex.mapper.MapperManga;
import mangadex.repository.GenereRepository;
import mangadex.repository.MangaRepository;
import mangadex.repository.ReportRepository;

@Service
@Transactional(readOnly = true)
public class DataBaseService {

	private final MangaRepository mangaRepository;
	private final MapperManga mapper;
	private final JPAQueryFactory queryFactory;
	private final GenereRepository genereRepository;

	public DataBaseService(MangaRepository mangaRepository, MapperManga mapper, JPAQueryFactory queryFactory,
			GenereRepository genereRepository) {
		this.mangaRepository = mangaRepository;
		this.mapper = mapper;
		this.queryFactory = queryFactory;
		this.genereRepository = genereRepository;
	}
	


	public Page<MangadexDTO> search(MangaSearchRequest request, Pageable pageable) {

	    QManga manga = QManga.manga;

	    BooleanBuilder where = buildWhere(request);

	    List<String> ids = queryFactory.select(manga.id).from(manga).where(where)
	            .orderBy(buildOrderBy(pageable, manga)).offset(pageable.getOffset()).limit(pageable.getPageSize())
	            .fetch();
	    
	    Long total = queryFactory.select(manga.count()).from(manga).where(where).fetchOne();

	    if (ids.isEmpty()) {
	        return new PageImpl<>(List.of(), pageable, total);
	    }

	    List<Manga> fetched = queryFactory.selectDistinct(manga).from(manga)
	            .leftJoin(manga.generi).fetchJoin()
	            .where(manga.id.in(ids))
	            .fetch();

	    Map<String, Manga> byId = fetched.stream()
	            .collect(Collectors.toMap(Manga::getId, Function.identity()));

	    List<MangadexDTO> result = ids.stream()
	            .map(byId::get)
	            .filter(Objects::nonNull)
	            .map(mapper::toMangaDTO)
	            .toList();

	    return new PageImpl<>(result, pageable, total);
	}

	public List<MangadexDTO> getLatestManga(Integer limit, String genere) {
	    Pageable pageable = PageRequest.of(0, limit);

	    List<String> ids = mangaRepository.findLatestIds(pageable, genere);

	    if (ids.isEmpty()) return List.of();

	    Map<String, Manga> byId = mangaRepository.findByIdInWithGeneri(ids)
	            .stream()
	            .collect(Collectors.toMap(Manga::getId, Function.identity()));

	    return ids.stream()
	            .map(byId::get)
	            .filter(Objects::nonNull)
	            .map(mapper::toMangaDTO)
	            .toList();
	}

	public List<GenereFrontendDTO> getAllGenres() {
		return genereRepository.findAll().stream().map(mapper::toGenereFrontendDTO).toList();
	}

	private BooleanBuilder buildWhere(MangaSearchRequest request) {

		QManga manga = QManga.manga;

		BooleanBuilder where = new BooleanBuilder();

		if (request.minYear() != null) {

			where.and(manga.annoPubblicazione.goe(request.minYear()));
		}

		if (request.maxYear() != null) {

			where.and(manga.annoPubblicazione.loe(request.maxYear()));
		}

		if (request.minRating() != null) {

			where.and(manga.bayesianRating.goe(request.minRating()));
		}

		if (request.maxRating() != null) {

			where.and(manga.bayesianRating.loe(request.maxRating()));
		}

		if (request.originalLanguage() != null && !request.originalLanguage().isBlank()) {

			where.and(manga.originalLanguage.eq(request.originalLanguage()));
		}

		if (request.includedGenres() != null && !request.includedGenres().isEmpty()) {

			for (Integer genreId : request.includedGenres()) {

				where.and(manga.generi.any().id.eq(genreId));
			}

		}

		if (request.excludedGenres() != null && !request.excludedGenres().isEmpty()) {

			QGenere genere = QGenere.genere1;

			where.and(

					JPAExpressions.selectOne().from(genere)
							.where(genere.in(manga.generi).and(genere.id.in(request.excludedGenres()))).notExists()

			);
		}

		return where;

	}

	private OrderSpecifier<?> buildOrderBy(Pageable pageable, QManga manga) {

		Sort.Order order = pageable.getSort().stream().findFirst().orElse(null);

		if (order == null) {
			return manga.lastChapterDate.desc();
		}

		Order direction = order.isAscending() ? Order.ASC : Order.DESC;

		return switch (order.getProperty()) {

		case "annoPubblicazione" -> new OrderSpecifier<>(direction, manga.annoPubblicazione);

		case "bayesianRating" -> new OrderSpecifier<>(direction, manga.bayesianRating);

		case "followersCount" -> new OrderSpecifier<>(direction, manga.followersCount);
		
		case "lastChapterDate" -> new OrderSpecifier<>(direction, manga.lastChapterDate);

		default -> manga.lastChapterDate.desc();
		};
	}

}
