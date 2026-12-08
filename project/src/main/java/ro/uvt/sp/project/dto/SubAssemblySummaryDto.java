package ro.uvt.sp.project.dto;

import java.util.UUID;

public record SubAssemblySummaryDto(
        UUID id,
        String name,
        String description
) {
}
