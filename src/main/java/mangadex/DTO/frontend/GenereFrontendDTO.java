package mangadex.DTO.frontend;

public class GenereFrontendDTO {
	
	public Integer id;
	public String genere;
	public String categoria;
	
	public GenereFrontendDTO() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	public GenereFrontendDTO(Integer id, String genere, String categoria) {
		super();
		this.id = id;
		this.genere = genere;
		this.categoria = categoria;
	}
	
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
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

}
