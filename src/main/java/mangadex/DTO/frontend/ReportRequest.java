package mangadex.DTO.frontend;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReportRequest {

    @NotBlank
    private String type;

    @NotBlank
    @Size(min = 10, max = 500)
    private String description;

	public ReportRequest() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ReportRequest(@NotBlank String type, @NotBlank @Size(min = 10, max = 500) String description) {
		super();
		this.type = type;
		this.description = description;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
    
    
}