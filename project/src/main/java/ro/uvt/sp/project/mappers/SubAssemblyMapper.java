package ro.uvt.sp.project.mappers;

import org.springframework.stereotype.Component;
import ro.uvt.sp.project.dto.CreateSubAssemblyRequest;
import ro.uvt.sp.project.dto.StepSummaryDto;
import ro.uvt.sp.project.dto.SubAssemblyDetailDto;
import ro.uvt.sp.project.dto.SubAssemblySummaryDto;
import ro.uvt.sp.project.dto.UpdateSubAssemblyRequest;
import ro.uvt.sp.project.entities.Step;
import ro.uvt.sp.project.entities.SubAssembly;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class SubAssemblyMapper {

    private final StepMapper stepMapper;

    public SubAssemblyMapper(StepMapper stepMapper) {
        this.stepMapper = stepMapper;
    }

    public SubAssemblySummaryDto toSummaryDto(SubAssembly subAssembly) {
        Objects.requireNonNull(subAssembly, "SubAssembly must not be null");
        return new SubAssemblySummaryDto(
                subAssembly.getId(),
                subAssembly.getName(),
                subAssembly.getDescription()
        );
    }

    public SubAssemblyDetailDto toDetailDto(SubAssembly subAssembly) {
        Objects.requireNonNull(subAssembly, "SubAssembly must not be null");
        List<StepSummaryDto> steps = subAssembly.getComponents().stream()
                .filter(Step.class::isInstance)
                .map(Step.class::cast)
                .sorted(Comparator.comparingInt(Step::getStepNumber))
                .map(stepMapper::toSummaryDto)
                .toList();
        return new SubAssemblyDetailDto(
                subAssembly.getId(),
                subAssembly.getName(),
                subAssembly.getDescription(),
                steps
        );
    }

    public SubAssembly toEntity(CreateSubAssemblyRequest request) {
        Objects.requireNonNull(request, "CreateSubAssemblyRequest must not be null");
        return new SubAssembly(request.name(), request.description());
    }

    public void applyPatch(SubAssembly subAssembly, UpdateSubAssemblyRequest request) {
        Objects.requireNonNull(subAssembly, "SubAssembly must not be null");
        if (request == null) {
            return;
        }
        if (request.name() != null) {
            subAssembly.setName(request.name());
        }
        if (request.description() != null) {
            subAssembly.setDescription(request.description());
        }
    }
}
