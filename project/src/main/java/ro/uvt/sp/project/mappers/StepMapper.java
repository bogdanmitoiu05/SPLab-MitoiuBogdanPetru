package ro.uvt.sp.project.mappers;

import org.springframework.stereotype.Component;
import ro.uvt.sp.project.dto.CreateStepRequest;
import ro.uvt.sp.project.dto.StepSummaryDto;
import ro.uvt.sp.project.entities.Step;

import java.util.Objects;

@Component
public class StepMapper {

    public StepSummaryDto toSummaryDto(Step step) {
        Objects.requireNonNull(step, "Step must not be null");
        return new StepSummaryDto(step.getId(), step.getStepNumber(), step.getTitle());
    }

    public Step toEntity(CreateStepRequest request) {
        Objects.requireNonNull(request, "CreateStepRequest must not be null");
        return new Step(request.stepNumber(), request.title());
    }
}
