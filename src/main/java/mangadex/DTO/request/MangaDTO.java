package mangadex.DTO.request;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@JsonIgnoreProperties(ignoreUnknown = true)
public class MangaDTO {
	
	private String id ;
	private MangaAttributesDTO attributes ;
	private String publishAt;
	private List<RelationshipDTO> relationships;


	public List<RelationshipDTO> getRelationships() {
		return relationships;
	}

	public void setRelationships(List<RelationshipDTO> relationships) {
		this.relationships = relationships;
	}

	public String getPublishAt() {
		return publishAt;
	}

	public void setPublishAt(String publishAt) {
		this.publishAt = publishAt;
	}

	public String getId() {
		return id;
	}
	
	public MangaAttributesDTO getAttributes() {
		return attributes;
	}
	
	public String getMangadexUrl() {
	    if (this.getId() == null) {
	        return null;
	    }
	    
	    return "https://mangadex.org/title/" + this.getId();
	}

     

}
