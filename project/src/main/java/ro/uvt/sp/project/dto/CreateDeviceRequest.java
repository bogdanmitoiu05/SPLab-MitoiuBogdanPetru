package ro.uvt.sp.project.dto;

public record CreateDeviceRequest(
        String name,
        String manufacturer,
        String modelNumber
) {
}
