package mangadex.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "manga")
public class Manga {

	@Id
	@Column(name = "id", length = 36, columnDefinition = "CHAR(36)")
	private String id;

	@Column(nullable = false, length = 500)
	private String title;

	@Lob
	@Column(columnDefinition = "MEDIUMTEXT")
	private String descrizione;

	private String copertina;

	@Column(nullable = false, unique = true, length = 500)
	private String link;

	@Column(name = "anno_pubblicazione")
	private Short annoPubblicazione;

	@Column(name = "original_language", length = 10)
	private String originalLanguage;

	@Column(name = "last_chapter_date", nullable = false)
	private LocalDateTime lastChapterDate;

	@Column(name = "bayesian_rating", precision = 4, scale = 2)
	private BigDecimal bayesianRating;

	@Column(name = "followers_count", nullable = false)
	private Integer followersCount = 0;

	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", insertable = false, updatable = false)
	private LocalDateTime updatedAt;

	@ManyToMany(fetch = FetchType.LAZY, cascade = { CascadeType.MERGE })
	@JoinTable(name = "manga_genere", joinColumns = @JoinColumn(name = "manga_id"), inverseJoinColumns = @JoinColumn(name = "genere_id"))
	private Set<Genere> generi = new HashSet<>();

	public Manga() {
	}
	
	

	public String getOriginalLanguage() {
		return originalLanguage;
	}



	public void setOriginalLanguage(String originalLanguage) {
		this.originalLanguage = originalLanguage;
	}



	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescrizione() {
		return descrizione;
	}

	public void setDescrizione(String descrizione) {
		this.descrizione = descrizione;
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

	public LocalDateTime getLastChapterDate() {
		return lastChapterDate;
	}

	public void setLastChapterDate(LocalDateTime lastChapterDate) {
		this.lastChapterDate = lastChapterDate;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public Set<Genere> getGeneri() {
		return generi;
	}

	public void setGeneri(Set<Genere> generi) {
		this.generi = generi;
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
