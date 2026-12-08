package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.entities.Step;
import ro.uvt.sp.project.entities.SubAssembly;

import java.util.UUID;

public record DeleteStepCommand(UUID deviceId, UUID subassemblyId, UUID stepId)
        implements Command<Void> {

    @Override
    public Void execute(CommandContext context) {
        SubAssembly subAssembly = context.findSubAssembly(deviceId, subassemblyId);
        Step step = context.findChild(subAssembly, Step.class, stepId, "Step");
        subAssembly.remove(step);
        context.subAssemblyRepository().save(subAssembly);
        return null;
    }
}
