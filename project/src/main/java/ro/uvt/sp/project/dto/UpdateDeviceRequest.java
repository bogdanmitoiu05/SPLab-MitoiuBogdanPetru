package ro.uvt.sp.project.dto;

public record UpdateDeviceRequest(
        String name,
        String manufacturer,
        String modelNumber
) {
}
