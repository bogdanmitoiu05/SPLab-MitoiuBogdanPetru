package ro.uvt.sp.project.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import ro.uvt.sp.project.entities.EstimatedTime;

import java.util.List;
import java.util.UUID;

@Repository
public interface EstimatedTimeRepository extends CrudRepository<EstimatedTime, UUID> {

    @Override
    List<EstimatedTime> findAll();

    List<EstimatedTime> findByMinutes(int minutes);

    List<EstimatedTime> findByMinutesLessThanEqual(int maxMinutes);

    List<EstimatedTime> findByMinutesGreaterThanEqual(int minMinutes);

    List<EstimatedTime> findByNoteContainingIgnoreCase(String note);
}
