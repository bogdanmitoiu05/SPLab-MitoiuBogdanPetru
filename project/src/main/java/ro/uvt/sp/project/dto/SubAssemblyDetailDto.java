package ro.uvt.sp.project.dto;

import java.util.List;
import java.util.UUID;

public record SubAssemblyDetailDto(
        UUID id,
        String name,
        String description,
        List<StepSummaryDto> steps
) {
}
