package ro.uvt.sp.project.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import ro.uvt.sp.project.entities.WarningCallout;

import java.util.UUID;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = StepComponentResponseDto.InstructionDto.class, name = "INSTRUCTION"),
        @JsonSubTypes.Type(value = StepComponentResponseDto.EstimatedTimeDto.class, name = "ESTIMATED_TIME"),
        @JsonSubTypes.Type(value = StepComponentResponseDto.WarningCalloutDto.class, name = "WARNING_CALLOUT"),
        @JsonSubTypes.Type(value = StepComponentResponseDto.DiagramProxyDto.class, name = "DIAGRAM")
})
public sealed interface StepComponentResponseDto {

    UUID id();

    record InstructionDto(UUID id, String text) implements StepComponentResponseDto {
    }

    record EstimatedTimeDto(UUID id, int minutes, String note) implements StepComponentResponseDto {
    }

    record WarningCalloutDto(UUID id, WarningCallout.Severity severity, String message)
            implements StepComponentResponseDto {
    }

    record DiagramProxyDto(UUID id, String filePath, String altText) implements StepComponentResponseDto {
    }
}
