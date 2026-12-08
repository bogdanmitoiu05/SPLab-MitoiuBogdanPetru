package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.DeviceSummaryDto;

import java.util.List;

public record GetAllDevicesCommand() implements Command<List<DeviceSummaryDto>> {

    @Override
    public List<DeviceSummaryDto> execute(CommandContext context) {
        return context.deviceRepository().findAll().stream()
                .map(context.deviceMapper()::toSummaryDto)
                .toList();
    }
}
