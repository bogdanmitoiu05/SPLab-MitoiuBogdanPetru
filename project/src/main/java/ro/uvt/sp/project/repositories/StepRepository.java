package ro.uvt.sp.project.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import ro.uvt.sp.project.entities.Step;

import java.util.List;
import java.util.UUID;

@Repository
public interface StepRepository extends CrudRepository<Step, UUID> {

    @Override
    List<Step> findAll();

    List<Step> findAllByOrderByStepNumberAsc();

    List<Step> findByStepNumber(int stepNumber);

    List<Step> findByTitleContainingIgnoreCase(String title);

    boolean existsByTitleIgnoreCase(String title);
}
