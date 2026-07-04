package mangadex.DTO.response;

import java.util.List;

public class ResponseDTO {

	private String limit;
	private String offset;
	private int total;
	private List<MangaResponseDTO> data;

	public ResponseDTO() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ResponseDTO(String limit, String offset, int total, List<MangaResponseDTO> data) {
		super();
		this.limit = limit;
		this.offset = offset;
		this.total = total;
		this.data = data;
	}

	public int getTotal() {
		return total;
	}
	
	public void setTotal(int total) {
		this.total = total;
	}

	public String getLimit() {
		return limit;
	}

	public void setLimit(String limit) {
		this.limit = limit;
	}

	public String getOffset() {
		return offset;
	}

	public void setOffset(String offset) {
		this.offset = offset;
	}

	public List<MangaResponseDTO> getData() {
		return data;
	}

	public void setData(List<MangaResponseDTO> data) {
		this.data = data;
	}

}
