package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.DeviceDetailDto;

import java.util.UUID;

public record GetDeviceByIdCommand(UUID deviceId) implements Command<DeviceDetailDto> {

    @Override
    public DeviceDetailDto execute(CommandContext context) {
        return context.deviceMapper().toDetailDto(context.findDevice(deviceId));
    }
}
