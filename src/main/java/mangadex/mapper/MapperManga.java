package mangadex.mapper;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import mangadex.DTO.frontend.GenereFrontendDTO;
import mangadex.DTO.frontend.MangadexDTO;
import mangadex.DTO.frontend.ReportRequest;
import mangadex.DTO.response.GenereDTO;
import mangadex.DTO.response.MangaResponseDTO;
import mangadex.entity.Genere;
import mangadex.entity.Manga;
import mangadex.entity.Report;

@Mapper(componentModel = "spring")
public interface MapperManga {

	@Mapping(target = "lastChapterDate", source = "publishAt")
	@Mapping(target = "descrizione", source = "description")
	Manga toMangaEntity(MangaResponseDTO dto);
	
	default LocalDateTime mapStringToLocalDateTime(String publishAt) {
        if (publishAt == null || publishAt.isBlank()) {
            return null;
        }
        return OffsetDateTime.parse(publishAt).toLocalDateTime();
    }

	@Mapping(target = "description", source = "descrizione")
	MangadexDTO toMangaDTO(Manga entity);
	
	Report toReportEntity(ReportRequest dto);

	Genere toGenereEntity(GenereDTO dto);
	
	GenereFrontendDTO toGenereFrontendDTO(Genere entity);

}