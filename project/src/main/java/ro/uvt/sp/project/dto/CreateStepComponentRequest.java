package ro.uvt.sp.project.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import ro.uvt.sp.project.entities.WarningCallout;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CreateStepComponentRequest.InstructionRequest.class, name = "INSTRUCTION"),
        @JsonSubTypes.Type(value = CreateStepComponentRequest.EstimatedTimeRequest.class, name = "ESTIMATED_TIME"),
        @JsonSubTypes.Type(value = CreateStepComponentRequest.WarningCalloutRequest.class, name = "WARNING_CALLOUT"),
        @JsonSubTypes.Type(value = CreateStepComponentRequest.DiagramProxyRequest.class, name = "DIAGRAM")
})
public sealed interface CreateStepComponentRequest {

    record InstructionRequest(String text) implements CreateStepComponentRequest {
    }

    record EstimatedTimeRequest(int minutes, String note) implements CreateStepComponentRequest {
    }

    record WarningCalloutRequest(WarningCallout.Severity severity, String message)
            implements CreateStepComponentRequest {
    }

    record DiagramProxyRequest(String filePath, String altText) implements CreateStepComponentRequest {
    }
}
