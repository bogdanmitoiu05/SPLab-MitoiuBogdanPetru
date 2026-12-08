package ro.uvt.sp.project.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.uvt.sp.project.commands.AddStepComponentCommand;
import ro.uvt.sp.project.commands.CommandExecutor;
import ro.uvt.sp.project.commands.CreateStepCommand;
import ro.uvt.sp.project.commands.DeleteStepCommand;
import ro.uvt.sp.project.commands.GetStepComponentsCommand;
import ro.uvt.sp.project.commands.GetStepsBySubAssemblyCommand;
import ro.uvt.sp.project.commands.RemoveStepComponentCommand;
import ro.uvt.sp.project.dto.CreateStepComponentRequest;
import ro.uvt.sp.project.dto.CreateStepRequest;
import ro.uvt.sp.project.dto.IdResponse;
import ro.uvt.sp.project.dto.StepComponentResponseDto;
import ro.uvt.sp.project.dto.StepSummaryDto;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/devices/{UUID}/subassembly/{subassemblyId}/steps")
public class StepController {

    private final CommandExecutor commandExecutor;

    public StepController(CommandExecutor commandExecutor) {
        this.commandExecutor = commandExecutor;
    }

    @GetMapping
    public ResponseEntity<List<StepSummaryDto>> getSteps(
            @PathVariable("UUID") UUID deviceId,
            @PathVariable UUID subassemblyId
    ) {
        return ResponseEntity.ok(
                commandExecutor.execute(new GetStepsBySubAssemblyCommand(deviceId, subassemblyId))
        );
    }

    @GetMapping("/{stepId}")
    public ResponseEntity<List<StepComponentResponseDto>> getStepComponents(
            @PathVariable("UUID") UUID deviceId,
            @PathVariable UUID subassemblyId,
            @PathVariable UUID stepId
    ) {
        return ResponseEntity.ok(
                commandExecutor.execute(new GetStepComponentsCommand(deviceId, subassemblyId, stepId))
        );
    }

    @PostMapping
    public ResponseEntity<IdResponse> createStep(
            @PathVariable("UUID") UUID deviceId,
            @PathVariable UUID subassemblyId,
            @RequestBody CreateStepRequest request
    ) {
        IdResponse created = commandExecutor.execute(new CreateStepCommand(deviceId, subassemblyId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{stepId}")
    public ResponseEntity<IdResponse> addComponentToStep(
            @PathVariable("UUID") UUID deviceId,
            @PathVariable UUID subassemblyId,
            @PathVariable UUID stepId,
            @RequestBody CreateStepComponentRequest request
    ) {
        IdResponse created = commandExecutor.execute(
                new AddStepComponentCommand(deviceId, subassemblyId, stepId, request)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{stepId}/{idComponent}")
    public ResponseEntity<Void> removeComponentFromStep(
            @PathVariable("UUID") UUID deviceId,
            @PathVariable UUID subassemblyId,
            @PathVariable UUID stepId,
            @PathVariable("idComponent") UUID componentId
    ) {
        commandExecutor.execute(
                new RemoveStepComponentCommand(deviceId, subassemblyId, stepId, componentId)
        );
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{stepId}")
    public ResponseEntity<Void> deleteStep(
            @PathVariable("UUID") UUID deviceId,
            @PathVariable UUID subassemblyId,
            @PathVariable UUID stepId
    ) {
        commandExecutor.execute(new DeleteStepCommand(deviceId, subassemblyId, stepId));
        return ResponseEntity.noContent().build();
    }
}
