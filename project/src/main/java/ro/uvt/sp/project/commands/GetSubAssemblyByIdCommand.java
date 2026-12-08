package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.SubAssemblyDetailDto;
import ro.uvt.sp.project.entities.SubAssembly;

import java.util.UUID;

public record GetSubAssemblyByIdCommand(UUID deviceId, UUID subassemblyId)
        implements Command<SubAssemblyDetailDto> {

    @Override
    public SubAssemblyDetailDto execute(CommandContext context) {
        SubAssembly subAssembly = context.findSubAssembly(deviceId, subassemblyId);
        return context.subAssemblyMapper().toDetailDto(subAssembly);
    }
}
