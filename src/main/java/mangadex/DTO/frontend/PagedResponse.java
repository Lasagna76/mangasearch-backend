package mangadex.DTO.frontend;

import java.util.List;

public record PagedResponse<T>(

        List<T> content,

        int page,

        int totalPages,

        long totalElements

) {
}
