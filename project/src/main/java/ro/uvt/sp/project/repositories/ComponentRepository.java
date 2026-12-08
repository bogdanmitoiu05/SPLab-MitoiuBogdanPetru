package ro.uvt.sp.project.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import ro.uvt.sp.project.entities.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ComponentRepository extends CrudRepository<Component, UUID> {

    @Override
    List<Component> findAll();

    Optional<Component> getComponentById(UUID id);

    boolean existsComponentById(UUID id);

    void deleteComponentById(UUID id);
}
