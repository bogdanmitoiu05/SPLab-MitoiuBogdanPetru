package ro.uvt.sp.project.mappers;

import org.springframework.stereotype.Component;
import ro.uvt.sp.project.dto.CreateDeviceRequest;
import ro.uvt.sp.project.dto.DeviceDetailDto;
import ro.uvt.sp.project.dto.DeviceSummaryDto;
import ro.uvt.sp.project.dto.SubAssemblySummaryDto;
import ro.uvt.sp.project.dto.UpdateDeviceRequest;
import ro.uvt.sp.project.entities.Device;
import ro.uvt.sp.project.entities.SubAssembly;

import java.util.List;
import java.util.Objects;

@Component
public class DeviceMapper {

    private final SubAssemblyMapper subAssemblyMapper;

    public DeviceMapper(SubAssemblyMapper subAssemblyMapper) {
        this.subAssemblyMapper = subAssemblyMapper;
    }

    public DeviceSummaryDto toSummaryDto(Device device) {
        Objects.requireNonNull(device, "Device must not be null");
        return new DeviceSummaryDto(
                device.getId(),
                device.getName(),
                device.getManufacturer(),
                device.getModelNumber()
        );
    }

    public DeviceDetailDto toDetailDto(Device device) {
        Objects.requireNonNull(device, "Device must not be null");
        List<SubAssemblySummaryDto> subAssemblies = device.getComponents().stream()
                .filter(SubAssembly.class::isInstance)
                .map(SubAssembly.class::cast)
                .map(subAssemblyMapper::toSummaryDto)
                .toList();
        return new DeviceDetailDto(
                device.getId(),
                device.getName(),
                device.getManufacturer(),
                device.getModelNumber(),
                subAssemblies
        );
    }

    public Device toEntity(CreateDeviceRequest request) {
        Objects.requireNonNull(request, "CreateDeviceRequest must not be null");
        return new Device(request.name(), request.manufacturer(), request.modelNumber());
    }

    public void applyPatch(Device device, UpdateDeviceRequest request) {
        Objects.requireNonNull(device, "Device must not be null");
        if (request == null) {
            return;
        }
        if (request.name() != null) {
            device.setName(request.name());
        }
        if (request.manufacturer() != null) {
            device.setManufacturer(request.manufacturer());
        }
        if (request.modelNumber() != null) {
            device.setModelNumber(request.modelNumber());
        }
    }
}
