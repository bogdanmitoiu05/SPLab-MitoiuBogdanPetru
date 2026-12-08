package ro.uvt.sp.project.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import ro.uvt.sp.project.entities.ComponentContainer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ComponentContainerRepository extends CrudRepository<ComponentContainer, UUID> {

    @Override
    List<ComponentContainer> findAll();

    Optional<ComponentContainer> getComponentContainerById(UUID id);

    boolean existsComponentContainerById(UUID id);

    void deleteComponentContainerById(UUID id);
}
