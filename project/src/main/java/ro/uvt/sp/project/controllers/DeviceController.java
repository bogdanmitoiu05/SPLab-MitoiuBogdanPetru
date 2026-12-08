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
import ro.uvt.sp.project.commands.CreateDeviceCommand;
import ro.uvt.sp.project.commands.DeleteDeviceCommand;
import ro.uvt.sp.project.commands.GetAllDevicesCommand;
import ro.uvt.sp.project.commands.GetDeviceByIdCommand;
import ro.uvt.sp.project.commands.UpdateDeviceCommand;
import ro.uvt.sp.project.dto.CreateDeviceRequest;
import ro.uvt.sp.project.dto.DeleteDeviceRequest;
import ro.uvt.sp.project.dto.DeviceDetailDto;
import ro.uvt.sp.project.dto.DeviceSummaryDto;
import ro.uvt.sp.project.dto.IdResponse;
import ro.uvt.sp.project.dto.UpdateDeviceRequest;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final CommandExecutor commandExecutor;

    public DeviceController(CommandExecutor commandExecutor) {
        this.commandExecutor = commandExecutor;
    }

    @GetMapping
    public ResponseEntity<List<DeviceSummaryDto>> getAllDevices() {
        return ResponseEntity.ok(commandExecutor.execute(new GetAllDevicesCommand()));
    }

    @GetMapping("/{UUID}")
    public ResponseEntity<DeviceDetailDto> getDevice(@PathVariable("UUID") UUID deviceId) {
        return ResponseEntity.ok(commandExecutor.execute(new GetDeviceByIdCommand(deviceId)));
    }

    @PostMapping
    public ResponseEntity<IdResponse> createDevice(@RequestBody CreateDeviceRequest request) {
        IdResponse created = commandExecutor.execute(new CreateDeviceCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{UUID}")
    public ResponseEntity<DeviceSummaryDto> updateDevice(
            @PathVariable("UUID") UUID deviceId,
            @RequestBody UpdateDeviceRequest request
    ) {
        return ResponseEntity.ok(commandExecutor.execute(new UpdateDeviceCommand(deviceId, request)));
    }

    @DeleteMapping("/{UUID}")
    public ResponseEntity<Void> deleteDevice(
            @PathVariable("UUID") UUID deviceId,
            @RequestBody(required = false) DeleteDeviceRequest request
    ) {
        commandExecutor.execute(new DeleteDeviceCommand(deviceId, request));
        return ResponseEntity.noContent().build();
    }
}
