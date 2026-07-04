package mangadex.DTO.request;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;



@JsonIgnoreProperties(ignoreUnknown = true)
public class TagDTO {
	
	private String id;

	private TagAttributesDTO attributes;

	public TagAttributesDTO getAttributes() {
		return attributes;
	}

	public void setAttributes(TagAttributesDTO attributes) {
		this.attributes = attributes;
	}
	
	public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}
	
	


}
