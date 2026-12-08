package ro.uvt.sp.project.dto;

import java.util.UUID;

public record DeviceSummaryDto(
        UUID id,
        String name,
        String manufacturer,
        String modelNumber
) {
}
