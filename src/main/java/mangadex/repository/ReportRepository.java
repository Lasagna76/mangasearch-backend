package mangadex.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import mangadex.entity.Report;

public interface ReportRepository extends JpaRepository<Report, Integer>{

}
