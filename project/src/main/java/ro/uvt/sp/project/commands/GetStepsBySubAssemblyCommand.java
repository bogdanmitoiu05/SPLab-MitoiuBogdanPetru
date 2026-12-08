package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.StepSummaryDto;
import ro.uvt.sp.project.entities.Step;
import ro.uvt.sp.project.entities.SubAssembly;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public record GetStepsBySubAssemblyCommand(UUID deviceId, UUID subassemblyId)
        implements Command<List<StepSummaryDto>> {

    @Override
    public List<StepSummaryDto> execute(CommandContext context) {
        SubAssembly subAssembly = context.findSubAssembly(deviceId, subassemblyId);
        return subAssembly.getComponents().stream()
                .filter(Step.class::isInstance)
                .map(Step.class::cast)
                .sorted(Comparator.comparingInt(Step::getStepNumber))
                .map(context.stepMapper()::toSummaryDto)
                .toList();
    }
}
