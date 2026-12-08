package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.CreateSubAssemblyRequest;
import ro.uvt.sp.project.dto.IdResponse;
import ro.uvt.sp.project.entities.Device;
import ro.uvt.sp.project.entities.SubAssembly;

import java.util.UUID;

public record CreateSubAssemblyCommand(UUID deviceId, CreateSubAssemblyRequest request)
        implements Command<IdResponse> {

    @Override
    public IdResponse execute(CommandContext context) {
        Device device = context.findDevice(deviceId);
        SubAssembly subAssembly = context.subAssemblyMapper().toEntity(request);
        device.add(subAssembly);
        context.deviceRepository().save(device);
        context.flush();
        return new IdResponse(subAssembly.getId());
    }
}
