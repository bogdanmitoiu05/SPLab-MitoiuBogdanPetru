package ro.uvt.sp.project.commands;

import ro.uvt.sp.project.dto.CreateStepRequest;
import ro.uvt.sp.project.dto.IdResponse;
import ro.uvt.sp.project.entities.Step;
import ro.uvt.sp.project.entities.SubAssembly;

import java.util.UUID;

public record CreateStepCommand(UUID deviceId, UUID subassemblyId, CreateStepRequest request)
        implements Command<IdResponse> {

    @Override
    public IdResponse execute(CommandContext context) {
        SubAssembly subAssembly = context.findSubAssembly(deviceId, subassemblyId);
        Step step = context.stepMapper().toEntity(request);
        subAssembly.add(step);
        context.subAssemblyRepository().save(subAssembly);
        context.flush();
        return new IdResponse(step.getId());
    }
}
