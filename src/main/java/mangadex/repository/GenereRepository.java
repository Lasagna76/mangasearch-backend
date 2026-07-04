package mangadex.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import mangadex.entity.Genere;

public interface GenereRepository extends JpaRepository<Genere,Integer>{

	 List<Genere> findByGenereIn(List<String> generi);
}
