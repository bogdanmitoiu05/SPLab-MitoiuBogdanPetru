package ro.uvt.sp.project.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.uvt.sp.project.commands.CommandExecutor;
import ro.uvt.sp.project.commands.CreateSubAssemblyCommand;
import ro.uvt.sp.project.commands.DeleteSubAssemblyCommand;
import ro.uvt.sp.project.commands.GetSubAssembliesByDeviceCommand;
import ro.uvt.sp.project.commands.GetSubAssemblyByIdCommand;
import ro.uvt.sp.project.commands.UpdateSubAssemblyCommand;
import ro.uvt.sp.project.dto.CreateSubAssemblyRequest;
import ro.uvt.sp.project.dto.IdResponse;
import ro.uvt.sp.project.dto.SubAssemblyDetailDto;
import ro.uvt.sp.project.dto.SubAssemblySummaryDto;
import ro.uvt.sp.project.dto.UpdateSubAssemblyRequest;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/devices/{UUID}/subassembly")
public class SubAssemblyController {

    private final CommandExecutor commandExecutor;

    public SubAssemblyController(CommandExecutor commandExecutor) {
        this.commandExecutor = commandExecutor;
    }

    @GetMapping
    public ResponseEntity<List<SubAssemblySummaryDto>> getSubAssemblies(
            @PathVariable("UUID") UUID deviceId
    ) {
        return ResponseEntity.ok(commandExecutor.execute(new GetSubAssembliesByDeviceCommand(deviceId)));
    }

    @GetMapping("/{subassemblyId}")
    public ResponseEntity<SubAssemblyDetailDto> getSubAssembly(
            @PathVariable("UUID") UUID deviceId,
            @PathVariable UUID subassemblyId
    ) {
        return ResponseEntity.ok(
                commandExecutor.execute(new GetSubAssemblyByIdCommand(deviceId, subassemblyId))
        );
    }

    @PostMapping
    public ResponseEntity<IdResponse> createSubAssembly(
            @PathVariable("UUID") UUID deviceId,
            @RequestBody CreateSubAssemblyRequest request
    ) {
        IdResponse created = commandExecutor.execute(new CreateSubAssemblyCommand(deviceId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{subassemblyId}")
    public ResponseEntity<SubAssemblySummaryDto> updateSubAssembly(
            @PathVariable("UUID") UUID deviceId,
            @PathVariable UUID subassemblyId,
            @RequestBody UpdateSubAssemblyRequest request
    ) {
        return ResponseEntity.ok(
                commandExecutor.execute(new UpdateSubAssemblyCommand(deviceId, subassemblyId, request))
        );
    }

    @DeleteMapping("/{subassemblyId}")
    public ResponseEntity<Void> deleteSubAssembly(
            @PathVariable("UUID") UUID deviceId,
            @PathVariable UUID subassemblyId
    ) {
        commandExecutor.execute(new DeleteSubAssemblyCommand(deviceId, subassemblyId));
        return ResponseEntity.noContent().build();
    }
}
