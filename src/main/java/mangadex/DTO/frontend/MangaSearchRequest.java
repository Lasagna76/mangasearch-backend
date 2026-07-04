package mangadex.DTO.frontend;

import java.math.BigDecimal;
import java.util.Set;

public record MangaSearchRequest(

		Integer minYear, Integer maxYear, BigDecimal minRating, BigDecimal maxRating, String originalLanguage,
		Set<Integer> includedGenres, Set<Integer> excludedGenres

) {

}
