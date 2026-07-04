package mangadex.DTO.request;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MangaAttributesDTO {

	@JsonProperty("title")
	private Map<String, String> title;
	@JsonProperty("altTitles")
	private List<Map<String, String>> altTitles;
	private Map<String, String> description;
	private Short year;
	@JsonProperty("tags")
	private List<TagDTO> tags;
	@JsonProperty("lastChapter")
	private String lastChapter;
	@JsonProperty("createdAt")
	private String createdAt;
	@JsonProperty("originalLanguage")
	private String originalLanguage;
	
	public String getOriginalLanguage() {
		return originalLanguage;
	}

	public void setOriginalLanguage(String originalLanguage) {
		this.originalLanguage = originalLanguage;
	}

	public String getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}

	public String getLastChapter() {
		return lastChapter;
	}

	public Short getYear() {
		return year;
	}

	public void setYear(Short year) {
		this.year = year;
	}

	public String getTitleEn() {

		if (title != null && title.containsKey("en")) {
			return title.get("en");
		}

		if (altTitles != null) {
			for (Map<String, String> altTitle : altTitles) {
				if (altTitle.containsKey("en")) {
					return altTitle.get("en");
				}
			}
		}

		if (title != null && !title.isEmpty()) {
			return title.values().iterator().next();
		}

		return "Unlucky";
	}

	public String getDescription() {
		return description != null ? description.get("en") : "";
	}
	
	public List<TagDTO> getTags() {
		return tags;
	}

//	public Map<String, String> getTagsMap() {
//		Map<String, String> tagsMap = new LinkedHashMap<>();
//
//		if (tags == null)
//			return tagsMap;
//
//		for (TagDTO tag : tags) {
//			String nameEn = tag.getAttributes().getName().get("en");
//			tagsMap.put(tag.getId(), nameEn);
//		}
//
//		return tagsMap;
//	}

}
