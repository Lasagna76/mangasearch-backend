package mangadex.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import mangadex.entity.Manga;

public interface MangaRepository extends JpaRepository<Manga, String> {

	@Query("""
	        SELECT m.id FROM Manga m
	        WHERE (:genere IS NULL OR EXISTS (
	            SELECT g FROM m.generi g WHERE g.genere = :genere
	        ))
	        AND NOT EXISTS (
	            SELECT g FROM m.generi g WHERE g.genere = 'Oneshot'
	        )
	        AND m.bayesianRating >= 8
	        ORDER BY m.lastChapterDate DESC
	        """)
	List<String> findLatestIds(Pageable pageable, @Param("genere") String genere);

	@Query("""
	        SELECT DISTINCT m FROM Manga m
	        LEFT JOIN FETCH m.generi
	        WHERE m.id IN :ids
	        """)
	List<Manga> findByIdInWithGeneri(@Param("ids") List<String> ids);

	List<Manga> findByIdIn(List<String> ids);

}
