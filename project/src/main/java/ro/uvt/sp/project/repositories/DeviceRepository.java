package ro.uvt.sp.project.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import ro.uvt.sp.project.entities.Device;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeviceRepository extends CrudRepository<Device, UUID> {

    @Override
    List<Device> findAll();

    Optional<Device> findByName(String name);

    List<Device> findByNameContainingIgnoreCase(String name);

    List<Device> findByManufacturerIgnoreCase(String manufacturer);

    Optional<Device> findByModelNumber(String modelNumber);

    boolean existsByNameIgnoreCase(String name);

    void deleteByName(String name);
}
