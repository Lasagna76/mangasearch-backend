package mangadex.DTO.request;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;


@JsonIgnoreProperties(ignoreUnknown = true)
public class TagAttributesDTO {
	
	@JsonProperty("name")
	private Map<String, String> name;
	
	@JsonProperty("group")
	private String group;
	
	public String getGroup() {
		return group;
	}
	
	public Map<String, String> getName() {
		return name;
	}
}
