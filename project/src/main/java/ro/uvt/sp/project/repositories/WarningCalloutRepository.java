package ro.uvt.sp.project.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import ro.uvt.sp.project.entities.WarningCallout;

import java.util.List;
import java.util.UUID;

@Repository
public interface WarningCalloutRepository extends CrudRepository<WarningCallout, UUID> {

    @Override
    List<WarningCallout> findAll();

    List<WarningCallout> findBySeverity(WarningCallout.Severity severity);

    List<WarningCallout> findByMessageContainingIgnoreCase(String message);

    boolean existsBySeverity(WarningCallout.Severity severity);

    void deleteBySeverity(WarningCallout.Severity severity);
}
