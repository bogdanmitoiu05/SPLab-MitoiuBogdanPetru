package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.DeviceSummaryDto;
import ro.uvt.sp.project.dto.UpdateDeviceRequest;
import ro.uvt.sp.project.entities.Device;

import java.util.UUID;

public record UpdateDeviceCommand(UUID deviceId, UpdateDeviceRequest request)
        implements Command<DeviceSummaryDto> {

    @Override
    public DeviceSummaryDto execute(CommandContext context) {
        Device device = context.findDevice(deviceId);
        context.deviceMapper().applyPatch(device, request);
        Device saved = context.deviceRepository().save(device);
        return context.deviceMapper().toSummaryDto(saved);
    }
}
