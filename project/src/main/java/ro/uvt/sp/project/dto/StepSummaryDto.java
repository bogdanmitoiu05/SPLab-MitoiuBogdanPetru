package ro.uvt.sp.project.dto;

import java.util.UUID;

public record StepSummaryDto(
        UUID id,
        int stepNumber,
        String title
) {
}
