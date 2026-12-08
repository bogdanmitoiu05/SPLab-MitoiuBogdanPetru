package ro.uvt.sp.project.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import ro.uvt.sp.project.entities.SubAssembly;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubAssemblyRepository extends CrudRepository<SubAssembly, UUID> {

    @Override
    List<SubAssembly> findAll();

    Optional<SubAssembly> findByName(String name);

    List<SubAssembly> findByNameContainingIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    void deleteByName(String name);
}
