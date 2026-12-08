package ro.uvt.sp.project.frontend.client;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.server.servlet.context.ServletWebServerInitializedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import ro.uvt.sp.project.controllers.GlobalExceptionHandler;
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
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * {@link RepairManualApiClient} implementation using Spring {@link RestClient}
 * against the {@code /api/devices} controller endpoints.
 */
@Service
public class RestRepairManualApiClient implements RepairManualApiClient {

    private static final ParameterizedTypeReference<List<DeviceSummaryDto>> DEVICE_LIST_TYPE =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<SubAssemblySummaryDto>> SUBASSEMBLY_LIST_TYPE =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<StepSummaryDto>> STEP_LIST_TYPE =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<StepComponentResponseDto>> COMPONENT_LIST_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient.Builder baseBuilder;
    private final String configuredBaseUrl;
    private final AtomicInteger serverPort;
    private final AtomicReference<RestClient> cachedClient = new AtomicReference<>();

    @Autowired
    public RestRepairManualApiClient(
            ObjectProvider<RestClient.Builder> builderProvider,
            @Value("${repairpro.api.base-url:}") String configuredBaseUrl,
            @Value("${server.port:8080}") int defaultPort
    ) {
        RestClient.Builder builder = builderProvider.getIfAvailable(RestClient::builder);
        this.baseBuilder = builder.requestFactory(new JdkClientHttpRequestFactory());
        this.configuredBaseUrl = configuredBaseUrl != null ? configuredBaseUrl.trim() : "";
        this.serverPort = new AtomicInteger(defaultPort > 0 ? defaultPort : 8080);
    }

    /**
     * Constructor intended for tests injecting a preconfigured {@link RestClient}.
     */
    public RestRepairManualApiClient(RestClient restClient) {
        this.baseBuilder = null;
        this.configuredBaseUrl = "";
        this.serverPort = new AtomicInteger(8080);
        this.cachedClient.set(Objects.requireNonNull(restClient, "RestClient must not be null"));
    }

    @EventListener
    public void onWebServerInitialized(ServletWebServerInitializedEvent event) {
        int port = event.getWebServer().getPort();
        if (port > 0 && serverPort.getAndSet(port) != port && configuredBaseUrl.isBlank()) {
            cachedClient.set(null);
        }
    }

    @Override
    public List<DeviceSummaryDto> getAllDevices() {
        return nonNullList(execute(() -> client().get()
                .uri("/api/devices")
                .retrieve()
                .body(DEVICE_LIST_TYPE)));
    }

    @Override
    public DeviceDetailDto getDevice(UUID deviceId) {
        return execute(() -> client().get()
                .uri("/api/devices/{deviceId}", deviceId)
                .retrieve()
                .body(DeviceDetailDto.class));
    }

    @Override
    public IdResponse createDevice(CreateDeviceRequest request) {
        return execute(() -> client().post()
                .uri("/api/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(IdResponse.class));
    }

    @Override
    public DeviceSummaryDto updateDevice(UUID deviceId, UpdateDeviceRequest request) {
        return execute(() -> client().patch()
                .uri("/api/devices/{deviceId}", deviceId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(DeviceSummaryDto.class));
    }

    @Override
    public void deleteDevice(UUID deviceId, DeleteDeviceRequest request) {
        executeVoid(() -> {
            RestClient.RequestBodySpec spec = client().method(HttpMethod.DELETE)
                    .uri("/api/devices/{deviceId}", deviceId);
            if (request != null) {
                spec.contentType(MediaType.APPLICATION_JSON).body(request);
            }
            spec.retrieve().toBodilessEntity();
        });
    }

    @Override
    public List<SubAssemblySummaryDto> getSubAssemblies(UUID deviceId) {
        return nonNullList(execute(() -> client().get()
                .uri("/api/devices/{deviceId}/subassembly", deviceId)
                .retrieve()
                .body(SUBASSEMBLY_LIST_TYPE)));
    }

    @Override
    public SubAssemblyDetailDto getSubAssembly(UUID deviceId, UUID subassemblyId) {
        return execute(() -> client().get()
                .uri("/api/devices/{deviceId}/subassembly/{subassemblyId}", deviceId, subassemblyId)
                .retrieve()
                .body(SubAssemblyDetailDto.class));
    }

    @Override
    public IdResponse createSubAssembly(UUID deviceId, CreateSubAssemblyRequest request) {
        return execute(() -> client().post()
                .uri("/api/devices/{deviceId}/subassembly", deviceId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(IdResponse.class));
    }

    @Override
    public SubAssemblySummaryDto updateSubAssembly(
            UUID deviceId,
            UUID subassemblyId,
            UpdateSubAssemblyRequest request
    ) {
        return execute(() -> client().patch()
                .uri("/api/devices/{deviceId}/subassembly/{subassemblyId}", deviceId, subassemblyId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(SubAssemblySummaryDto.class));
    }

    @Override
    public void deleteSubAssembly(UUID deviceId, UUID subassemblyId) {
        executeVoid(() -> client().delete()
                .uri("/api/devices/{deviceId}/subassembly/{subassemblyId}", deviceId, subassemblyId)
                .retrieve()
                .toBodilessEntity());
    }

    @Override
    public List<StepSummaryDto> getSteps(UUID deviceId, UUID subassemblyId) {
        return nonNullList(execute(() -> client().get()
                .uri("/api/devices/{deviceId}/subassembly/{subassemblyId}/steps", deviceId, subassemblyId)
                .retrieve()
                .body(STEP_LIST_TYPE)));
    }

    @Override
    public List<StepComponentResponseDto> getStepComponents(UUID deviceId, UUID subassemblyId, UUID stepId) {
        return nonNullList(execute(() -> client().get()
                .uri(
                        "/api/devices/{deviceId}/subassembly/{subassemblyId}/steps/{stepId}",
                        deviceId,
                        subassemblyId,
                        stepId
                )
                .retrieve()
                .body(COMPONENT_LIST_TYPE)));
    }

    @Override
    public IdResponse createStep(UUID deviceId, UUID subassemblyId, CreateStepRequest request) {
        return execute(() -> client().post()
                .uri("/api/devices/{deviceId}/subassembly/{subassemblyId}/steps", deviceId, subassemblyId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(IdResponse.class));
    }

    @Override
    public IdResponse addComponentToStep(
            UUID deviceId,
            UUID subassemblyId,
            UUID stepId,
            CreateStepComponentRequest request
    ) {
        return execute(() -> client().post()
                .uri(
                        "/api/devices/{deviceId}/subassembly/{subassemblyId}/steps/{stepId}",
                        deviceId,
                        subassemblyId,
                        stepId
                )
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(IdResponse.class));
    }

    @Override
    public void removeComponentFromStep(UUID deviceId, UUID subassemblyId, UUID stepId, UUID componentId) {
        executeVoid(() -> client().delete()
                .uri(
                        "/api/devices/{deviceId}/subassembly/{subassemblyId}/steps/{stepId}/{componentId}",
                        deviceId,
                        subassemblyId,
                        stepId,
                        componentId
                )
                .retrieve()
                .toBodilessEntity());
    }

    @Override
    public void deleteStep(UUID deviceId, UUID subassemblyId, UUID stepId) {
        executeVoid(() -> client().delete()
                .uri(
                        "/api/devices/{deviceId}/subassembly/{subassemblyId}/steps/{stepId}",
                        deviceId,
                        subassemblyId,
                        stepId
                )
                .retrieve()
                .toBodilessEntity());
    }

    private RestClient client() {
        RestClient existing = cachedClient.get();
        if (existing != null) {
            return existing;
        }
        String baseUrl = configuredBaseUrl.isBlank()
                ? "http://localhost:" + serverPort.get()
                : configuredBaseUrl;
        RestClient created = baseBuilder.clone().baseUrl(baseUrl).build();
        cachedClient.compareAndSet(null, created);
        return cachedClient.get();
    }

    private void executeVoid(Runnable action) {
        execute(() -> {
            action.run();
            return null;
        });
    }

    private <T> T execute(Supplier<T> call) {
        try {
            return call.get();
        } catch (RestClientResponseException ex) {
            throw translateResponseException(ex);
        } catch (RestClientException ex) {
            throw new ApiClientException(503, "Unable to reach RepairPro API: " + ex.getMessage(), ex);
        }
    }

    private ApiClientException translateResponseException(RestClientResponseException ex) {
        int status = ex.getStatusCode().value();
        String message = ex.getStatusText();
        try {
            GlobalExceptionHandler.ErrorResponse err =
                    ex.getResponseBodyAs(GlobalExceptionHandler.ErrorResponse.class);
            if (err != null && err.message() != null && !err.message().isBlank()) {
                message = err.message();
            }
        } catch (RuntimeException ignored) {
            String raw = ex.getResponseBodyAsString();
            if (!raw.isBlank()) {
                message = raw;
            }
        }
        if (message == null || message.isBlank()) {
            message = "Request failed with HTTP " + status;
        }
        return new ApiClientException(status, message, ex);
    }

    private static <T> List<T> nonNullList(List<T> items) {
        return items != null ? items : List.of();
    }
}
