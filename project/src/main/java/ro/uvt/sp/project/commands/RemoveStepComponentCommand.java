package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.entities.Component;
import ro.uvt.sp.project.entities.Step;

import java.util.UUID;

public record RemoveStepComponentCommand(
        UUID deviceId,
        UUID subassemblyId,
        UUID stepId,
        UUID componentId
) implements Command<Void> {

    @Override
    public Void execute(CommandContext context) {
        Step step = context.findStep(deviceId, subassemblyId, stepId);
        Component component = context.findStepComponent(step, componentId);
        step.remove(component);
        context.stepRepository().save(step);
        return null;
    }
}
