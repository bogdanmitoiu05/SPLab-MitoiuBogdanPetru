package ro.uvt.sp.project.frontend.client;

import ro.uvt.sp.project.dto.CreateDeviceRequest;
import ro.uvt.sp.project.dto.CreateStepComponentRequest;
import ro.uvt.sp.project.dto.CreateStepRequest;
import ro.uvt.sp.project.dto.CreateSubAssemblyRequest;
import ro.uvt.sp.project.dto.DeleteDeviceRequest;
import ro.uvt.sp.project.dto.DeviceDetailDto;
import ro.uvt.sp.project.dto.DeviceSummaryDto;
import ro.uvt.sp.project.dto.IdResponse;
import ro.uvt.sp.project.dto.StepComponentResponseDto;
import ro.uvt.sp.project.dto.StepSummaryDto;
import ro.uvt.sp.project.dto.SubAssemblyDetailDto;
import ro.uvt.sp.project.dto.SubAssemblySummaryDto;
import ro.uvt.sp.project.dto.UpdateDeviceRequest;
import ro.uvt.sp.project.dto.UpdateSubAssemblyRequest;

import java.util.List;
import java.util.UUID;

/**
 * Client facade wrapping the REST endpoints exposed by {@code DeviceController},
 * {@code SubAssemblyController}, and {@code StepController}.
 */
public interface RepairManualApiClient {

    List<DeviceSummaryDto> getAllDevices();

    DeviceDetailDto getDevice(UUID deviceId);

    IdResponse createDevice(CreateDeviceRequest request);

    DeviceSummaryDto updateDevice(UUID deviceId, UpdateDeviceRequest request);

    void deleteDevice(UUID deviceId, DeleteDeviceRequest request);

    List<SubAssemblySummaryDto> getSubAssemblies(UUID deviceId);

    SubAssemblyDetailDto getSubAssembly(UUID deviceId, UUID subassemblyId);

    IdResponse createSubAssembly(UUID deviceId, CreateSubAssemblyRequest request);

    SubAssemblySummaryDto updateSubAssembly(UUID deviceId, UUID subassemblyId, UpdateSubAssemblyRequest request);

    void deleteSubAssembly(UUID deviceId, UUID subassemblyId);

    List<StepSummaryDto> getSteps(UUID deviceId, UUID subassemblyId);

    List<StepComponentResponseDto> getStepComponents(UUID deviceId, UUID subassemblyId, UUID stepId);

    IdResponse createStep(UUID deviceId, UUID subassemblyId, CreateStepRequest request);

    IdResponse addComponentToStep(UUID deviceId, UUID subassemblyId, UUID stepId, CreateStepComponentRequest request);

    void removeComponentFromStep(UUID deviceId, UUID subassemblyId, UUID stepId, UUID componentId);

    void deleteStep(UUID deviceId, UUID subassemblyId, UUID stepId);
}
