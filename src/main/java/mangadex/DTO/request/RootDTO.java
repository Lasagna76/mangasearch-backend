package mangadex.DTO.request;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@JsonIgnoreProperties(ignoreUnknown = true)
public class RootDTO {
	
	private List<MangaDTO>data;
	private String limit ;
	private String offset ;
	

	public List<MangaDTO> getData() {
		return data;
	}
	
	public String getLimit() {
		return limit;
	}
	
	public String getOffset() {
		return offset;
	}
}
