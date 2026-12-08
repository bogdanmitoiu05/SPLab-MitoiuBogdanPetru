package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.SubAssemblySummaryDto;
import ro.uvt.sp.project.entities.Device;
import ro.uvt.sp.project.entities.SubAssembly;

import java.util.List;
import java.util.UUID;

public record GetSubAssembliesByDeviceCommand(UUID deviceId)
        implements Command<List<SubAssemblySummaryDto>> {

    @Override
    public List<SubAssemblySummaryDto> execute(CommandContext context) {
        Device device = context.findDevice(deviceId);
        return device.getComponents().stream()
                .filter(SubAssembly.class::isInstance)
                .map(SubAssembly.class::cast)
                .map(context.subAssemblyMapper()::toSummaryDto)
                .toList();
    }
}
