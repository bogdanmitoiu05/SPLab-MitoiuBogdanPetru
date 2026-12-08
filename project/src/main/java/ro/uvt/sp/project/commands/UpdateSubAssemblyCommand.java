package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.SubAssemblySummaryDto;
import ro.uvt.sp.project.dto.UpdateSubAssemblyRequest;
import ro.uvt.sp.project.entities.SubAssembly;

import java.util.UUID;

public record UpdateSubAssemblyCommand(
        UUID deviceId,
        UUID subassemblyId,
        UpdateSubAssemblyRequest request
) implements Command<SubAssemblySummaryDto> {

    @Override
    public SubAssemblySummaryDto execute(CommandContext context) {
        SubAssembly subAssembly = context.findSubAssembly(deviceId, subassemblyId);
        context.subAssemblyMapper().applyPatch(subAssembly, request);
        SubAssembly saved = context.subAssemblyRepository().save(subAssembly);
        return context.subAssemblyMapper().toSummaryDto(saved);
    }
}
