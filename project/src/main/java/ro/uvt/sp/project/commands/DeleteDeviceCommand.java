package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.DeleteDeviceRequest;
import ro.uvt.sp.project.entities.Device;

import java.util.UUID;

public record DeleteDeviceCommand(UUID deviceId, DeleteDeviceRequest request) implements Command<Void> {

    @Override
    public Void execute(CommandContext context) {
        Device device = context.findDevice(deviceId);
        context.deviceRepository().delete(device);
        return null;
    }
}
