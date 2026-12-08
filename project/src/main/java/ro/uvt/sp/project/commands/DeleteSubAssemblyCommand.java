package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.entities.Device;
import ro.uvt.sp.project.entities.SubAssembly;

import java.util.UUID;

public record DeleteSubAssemblyCommand(UUID deviceId, UUID subassemblyId) implements Command<Void> {

    @Override
    public Void execute(CommandContext context) {
        Device device = context.findDevice(deviceId);
        SubAssembly subAssembly = context.findChild(device, SubAssembly.class, subassemblyId, "SubAssembly");
        device.remove(subAssembly);
        context.deviceRepository().save(device);
        return null;
    }
}
