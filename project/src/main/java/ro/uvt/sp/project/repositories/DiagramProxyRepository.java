package ro.uvt.sp.project.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import ro.uvt.sp.project.entities.DiagramProxy;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DiagramProxyRepository extends CrudRepository<DiagramProxy, UUID> {

    @Override
    List<DiagramProxy> findAll();

    Optional<DiagramProxy> findByFilePath(String filePath);

    List<DiagramProxy> findByAltTextContainingIgnoreCase(String altText);

    boolean existsByFilePath(String filePath);

    void deleteByFilePath(String filePath);
}
