package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.CreateStepComponentRequest;
import ro.uvt.sp.project.dto.IdResponse;
import ro.uvt.sp.project.entities.Component;
import ro.uvt.sp.project.entities.Step;

import java.util.UUID;

public record AddStepComponentCommand(
        UUID deviceId,
        UUID subassemblyId,
        UUID stepId,
        CreateStepComponentRequest request
) implements Command<IdResponse> {

    @Override
    public IdResponse execute(CommandContext context) {
        Step step = context.findStep(deviceId, subassemblyId, stepId);
        Component component = context.componentMapper().toEntity(request);
        step.add(component);
        context.stepRepository().save(step);
        context.flush();
        return new IdResponse(component.getId());
    }
}
