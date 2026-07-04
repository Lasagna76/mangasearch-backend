package mangadex.DTO.response;

import java.math.BigDecimal;
import java.util.List;

public class MangaResponseDTO {

	private String id;
	private String title;
	private List<GenereDTO> generi;
	private String description;
	private String copertina;
	private String link;
	private Short annoPubblicazione;
	private String originalLanguage;
	private String publishAt;
	private BigDecimal bayesianRating;
	private Integer followersCount;

	public MangaResponseDTO() {
		super();
		// TODO Auto-generated constructor stub
	}

	public MangaResponseDTO(String title, List<GenereDTO> generi, String description, String copertina, String link,
			Short annoPubblicazione, String originalLanguage) {
		super();
		this.title = title;
		this.generi = generi;
		this.description = description;
		this.copertina = copertina;
		this.link = link;
		this.annoPubblicazione = annoPubblicazione;
		this.originalLanguage = originalLanguage;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getPublishAt() {
		return publishAt;
	}

	public void setPublishAt(String publishAt) {
		this.publishAt = publishAt;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public List<GenereDTO> getGeneri() {
		return generi;
	}

	public void setGeneri(List<GenereDTO> generi) {
		this.generi = generi;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getCopertina() {
		return copertina;
	}

	public void setCopertina(String copertina) {
		this.copertina = copertina;
	}

	public String getLink() {
		return link;
	}

	public void setLink(String link) {
		this.link = link;
	}

	public Short getAnnoPubblicazione() {
		return annoPubblicazione;
	}

	public void setAnnoPubblicazione(Short annoPubblicazione) {
		this.annoPubblicazione = annoPubblicazione;
	}

	public String getOriginalLanguage() {
		return originalLanguage;
	}

	public void setOriginalLanguage(String originalLanguage) {
		this.originalLanguage = originalLanguage;
	}

	public BigDecimal getBayesianRating() {
		return bayesianRating;
	}

	public void setBayesianRating(BigDecimal bayesianRating) {
		this.bayesianRating = bayesianRating;
	}

	public Integer getFollowersCount() {
		return followersCount;
	}

	public void setFollowersCount(Integer followersCount) {
		this.followersCount = followersCount;
	}

}
