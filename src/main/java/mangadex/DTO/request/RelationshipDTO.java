package mangadex.DTO.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RelationshipDTO {

	@JsonProperty("id")
    private String id;

    @JsonProperty("type")
    private String type;

    @JsonProperty("attributes")
    private RelationshipAttributesDTO attributes;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public RelationshipAttributesDTO getAttributes() {
		return attributes;
	}

	public void setAttributes(RelationshipAttributesDTO attributes) {
		this.attributes = attributes;
	}
    
	public static class RelationshipAttributesDTO {
		
        @JsonProperty("fileName")
        private String fileName;
        
		public String getFileName() {
			return fileName;
		}

		public void setFileName(String fileName) {
			this.fileName = fileName;
		}
		
		
    }
}
