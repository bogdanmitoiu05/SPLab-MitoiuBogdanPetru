package ro.uvt.sp.project.dto;

import java.util.List;
import java.util.UUID;

public record DeviceDetailDto(
        UUID id,
        String name,
        String manufacturer,
        String modelNumber,
        List<SubAssemblySummaryDto> subAssemblies
) {
}
