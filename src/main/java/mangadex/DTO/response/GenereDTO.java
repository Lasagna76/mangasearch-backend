package mangadex.DTO.response;

import java.util.Objects;

public class GenereDTO {
	
	public String genere;
	public String categoria;
	
	public GenereDTO() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	public GenereDTO(String genere, String categoria) {
		super();
		this.genere = genere;
		this.categoria = categoria;
	}
	
	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public String getGenere() {
		return genere;
	}
	
	public void setGenere(String genere) {
		this.genere = genere;
	}
	
	@Override
	public boolean equals(Object o) {
	    if (this == o) return true;
	    if (!(o instanceof GenereDTO other)) return false;
	    return Objects.equals(genere, other.genere);
	}

	@Override
	public int hashCode() {
	    return Objects.hash(genere);
	}
	

}
