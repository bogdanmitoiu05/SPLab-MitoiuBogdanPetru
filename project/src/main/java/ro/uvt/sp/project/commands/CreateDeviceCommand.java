package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.CreateDeviceRequest;
import ro.uvt.sp.project.dto.IdResponse;
import ro.uvt.sp.project.entities.Device;

public record CreateDeviceCommand(CreateDeviceRequest request) implements Command<IdResponse> {

    @Override
    public IdResponse execute(CommandContext context) {
        Device saved = context.deviceRepository().save(context.deviceMapper().toEntity(request));
        return new IdResponse(saved.getId());
    }
}
