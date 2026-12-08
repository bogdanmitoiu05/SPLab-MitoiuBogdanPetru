package ro.uvt.sp.project.commands;

import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import ro.uvt.sp.project.entities.Component;
import ro.uvt.sp.project.entities.ComponentContainer;
import ro.uvt.sp.project.entities.Device;
import ro.uvt.sp.project.entities.Step;
import ro.uvt.sp.project.entities.SubAssembly;
import ro.uvt.sp.project.mappers.ComponentMapper;
import ro.uvt.sp.project.mappers.DeviceMapper;
import ro.uvt.sp.project.mappers.StepMapper;
import ro.uvt.sp.project.mappers.SubAssemblyMapper;
import ro.uvt.sp.project.repositories.DeviceRepository;
import ro.uvt.sp.project.repositories.StepRepository;
import ro.uvt.sp.project.repositories.SubAssemblyRepository;

import java.util.Objects;
import java.util.UUID;

@org.springframework.stereotype.Component
public class CommandContext {

    private final DeviceRepository deviceRepository;
    private final SubAssemblyRepository subAssemblyRepository;
    private final StepRepository stepRepository;
    private final DeviceMapper deviceMapper;
    private final SubAssemblyMapper subAssemblyMapper;
    private final StepMapper stepMapper;
    private final ComponentMapper componentMapper;
    private final EntityManager entityManager;

    @Autowired
    public CommandContext(
            DeviceRepository deviceRepository,
            SubAssemblyRepository subAssemblyRepository,
            StepRepository stepRepository,
            DeviceMapper deviceMapper,
            SubAssemblyMapper subAssemblyMapper,
            StepMapper stepMapper,
            ComponentMapper componentMapper,
            EntityManager entityManager
    ) {
        this.deviceRepository = deviceRepository;
        this.subAssemblyRepository = subAssemblyRepository;
        this.stepRepository = stepRepository;
        this.deviceMapper = deviceMapper;
        this.subAssemblyMapper = subAssemblyMapper;
        this.stepMapper = stepMapper;
        this.componentMapper = componentMapper;
        this.entityManager = entityManager;
    }

    public DeviceRepository deviceRepository() {
        return deviceRepository;
    }

    public SubAssemblyRepository subAssemblyRepository() {
        return subAssemblyRepository;
    }

    public StepRepository stepRepository() {
        return stepRepository;
    }

    public DeviceMapper deviceMapper() {
        return deviceMapper;
    }

    public SubAssemblyMapper subAssemblyMapper() {
        return subAssemblyMapper;
    }

    public StepMapper stepMapper() {
        return stepMapper;
    }

    public ComponentMapper componentMapper() {
        return componentMapper;
    }

    public void flush() {
        if (entityManager != null) {
            entityManager.flush();
        }
    }

    public Device findDevice(UUID deviceId) {
        return deviceRepository.findById(deviceId)
                .orElseThrow(() -> ResourceNotFoundException.of("Device", deviceId));
    }

    public SubAssembly findSubAssembly(UUID deviceId, UUID subassemblyId) {
        return findChild(findDevice(deviceId), SubAssembly.class, subassemblyId, "SubAssembly");
    }

    public Step findStep(UUID deviceId, UUID subassemblyId, UUID stepId) {
        return findChild(findSubAssembly(deviceId, subassemblyId), Step.class, stepId, "Step");
    }

    public Component findStepComponent(Step step, UUID componentId) {
        return findChild(step, Component.class, componentId, "Component");
    }

    public <T extends Component> T findChild(
            ComponentContainer parent,
            Class<T> childType,
            UUID childId,
            String resourceName
    ) {
        return parent.getComponents().stream()
                .filter(childType::isInstance)
                .map(childType::cast)
                .filter(child -> Objects.equals(child.getId(), childId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        resourceName + " not found with id: " + childId + " under parent: " + parent.getId()
                ));
    }
}
