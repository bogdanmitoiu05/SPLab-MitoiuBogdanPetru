package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.StepComponentResponseDto;
import ro.uvt.sp.project.entities.Step;

import java.util.List;
import java.util.UUID;

public record GetStepComponentsCommand(UUID deviceId, UUID subassemblyId, UUID stepId)
        implements Command<List<StepComponentResponseDto>> {

    @Override
    public List<StepComponentResponseDto> execute(CommandContext context) {
        Step step = context.findStep(deviceId, subassemblyId, stepId);
        return step.getComponents().stream()
                .map(context.componentMapper()::toResponseDto)
                .toList();
    }
}
