package mangadex.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "genere")
public class Genere {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String genere;
    
    @Column(nullable = false,length = 30)
    private String categoria;

    @ManyToMany(mappedBy = "generi", fetch = FetchType.LAZY)
    private Set<Manga> manga = new HashSet<>();

    public Genere() {
    }
    
    

	public String getCategoria() {
		return categoria;
	}



	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}



	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getGenere() {
		return genere;
	}

	public void setGenere(String genere) {
		this.genere = genere;
	}

	public Set<Manga> getManga() {
		return manga;
	}

	public void setManga(Set<Manga> manga) {
		this.manga = manga;
	}



}
