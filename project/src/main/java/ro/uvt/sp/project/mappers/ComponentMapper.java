package ro.uvt.sp.project.mappers;

import ro.uvt.sp.project.dto.CreateStepComponentRequest;
import ro.uvt.sp.project.dto.StepComponentResponseDto;
import ro.uvt.sp.project.entities.Component;
import ro.uvt.sp.project.entities.DiagramProxy;
import ro.uvt.sp.project.entities.EstimatedTime;
import ro.uvt.sp.project.entities.Instruction;
import ro.uvt.sp.project.entities.WarningCallout;

import java.util.Objects;

@org.springframework.stereotype.Component
public class ComponentMapper {

    public StepComponentResponseDto toResponseDto(Component component) {
        Objects.requireNonNull(component, "Component must not be null");
        return switch (component) {
            case Instruction instruction ->
                    new StepComponentResponseDto.InstructionDto(instruction.getId(), instruction.getText());
            case EstimatedTime estimatedTime ->
                    new StepComponentResponseDto.EstimatedTimeDto(
                            estimatedTime.getId(),
                            estimatedTime.getMinutes(),
                            estimatedTime.getNote()
                    );
            case WarningCallout warningCallout ->
                    new StepComponentResponseDto.WarningCalloutDto(
                            warningCallout.getId(),
                            warningCallout.getSeverity(),
                            warningCallout.getMessage()
                    );
            case DiagramProxy diagramProxy ->
                    new StepComponentResponseDto.DiagramProxyDto(
                            diagramProxy.getId(),
                            diagramProxy.getFilePath(),
                            diagramProxy.getAltText()
                    );
            default -> throw new IllegalArgumentException(
                    "Unsupported step component type: " + component.getClass().getSimpleName()
            );
        };
    }

    public Component toEntity(CreateStepComponentRequest request) {
        Objects.requireNonNull(request, "CreateStepComponentRequest must not be null");
        return switch (request) {
            case CreateStepComponentRequest.InstructionRequest r ->
                    new Instruction(r.text());
            case CreateStepComponentRequest.EstimatedTimeRequest r ->
                    new EstimatedTime(r.minutes(), r.note());
            case CreateStepComponentRequest.WarningCalloutRequest r ->
                    new WarningCallout(r.severity(), r.message());
            case CreateStepComponentRequest.DiagramProxyRequest r ->
                    new DiagramProxy(r.filePath(), r.altText());
        };
    }
}
