package ro.uvt.sp.project.frontend.views;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParam;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import ro.uvt.sp.project.dto.CreateSubAssemblyRequest;
import ro.uvt.sp.project.dto.DeleteDeviceRequest;
import ro.uvt.sp.project.dto.DeviceDetailDto;
import ro.uvt.sp.project.dto.DeviceSummaryDto;
import ro.uvt.sp.project.dto.SubAssemblySummaryDto;
import ro.uvt.sp.project.dto.UpdateDeviceRequest;
import ro.uvt.sp.project.dto.UpdateSubAssemblyRequest;
import ro.uvt.sp.project.frontend.client.RepairManualApiClient;
import ro.uvt.sp.project.frontend.components.ConfirmDeleteDialog;
import ro.uvt.sp.project.frontend.components.DeviceFormDialog;
import ro.uvt.sp.project.frontend.components.SubAssemblyFormDialog;
import ro.uvt.sp.project.frontend.components.UiNotifications;
import ro.uvt.sp.project.frontend.components.ViewUtils;
import ro.uvt.sp.project.frontend.layout.MainLayout;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Device detail view displaying device metadata and its list of sub-assemblies.
 */
@Route(value = "devices/:deviceId", layout = MainLayout.class)
@PageTitle("RepairPro — Device Details")
public class DeviceDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final RepairManualApiClient apiClient;
    private UUID deviceId;
    private DeviceDetailDto currentDevice;

    public DeviceDetailView(RepairManualApiClient apiClient) {
        this.apiClient = apiClient;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Optional<UUID> parsed = ViewUtils.parseUuid(event.getRouteParameters(), "deviceId");
        if (parsed.isEmpty()) {
            removeAll();
            add(ViewUtils.createErrorState("Invalid device identifier."));
            return;
        }
        this.deviceId = parsed.get();
        loadDevice();
    }

    private void loadDevice() {
        removeAll();
        try {
            currentDevice = apiClient.getDevice(deviceId);
            List<SubAssemblySummaryDto> subAssemblies = apiClient.getSubAssemblies(deviceId);
            renderContent(currentDevice, subAssemblies);
        } catch (RuntimeException ex) {
            add(ViewUtils.createErrorState(UiNotifications.extractMessage(ex)));
        }
    }

    private void renderContent(DeviceDetailDto device, List<SubAssemblySummaryDto> subAssemblies) {
        add(ViewUtils.createBreadcrumb(
                new RouterLink("Devices", DevicesView.class),
                new Span(device.name())
        ));
        add(buildDeviceHeader(device));
        add(buildSubAssembliesToolbar());
        add(buildSubAssembliesGrid(subAssemblies));
    }

    private VerticalLayout buildDeviceHeader(DeviceDetailDto device) {
        H2 title = new H2(device.name());
        title.getStyle().set("margin", "0");

        String manufacturer = nonBlankOrFallback(device.manufacturer(), "Unknown manufacturer");
        String model = nonBlankOrFallback(device.modelNumber(), "No model number");
        Span meta = new Span(manufacturer + " • Model: " + model);
        meta.getStyle().set("color", "var(--lumo-secondary-text-color)");

        VerticalLayout info = new VerticalLayout(title, meta);
        info.setPadding(false);
        info.setSpacing(false);
        info.getStyle().set("gap", "var(--lumo-space-xs)");

        Button editButton = new Button("Edit Device", VaadinIcon.EDIT.create(), e -> openEditDeviceDialog(device));
        Button deleteButton = new Button("Delete Device", VaadinIcon.TRASH.create(), e -> openDeleteDeviceDialog(device));
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);

        HorizontalLayout actions = new HorizontalLayout(editButton, deleteButton);

        HorizontalLayout topRow = new HorizontalLayout(info, actions);
        topRow.setWidthFull();
        topRow.setAlignItems(FlexComponent.Alignment.CENTER);
        topRow.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        VerticalLayout card = new VerticalLayout(topRow);
        card.setWidthFull();
        card.setPadding(true);
        card.getStyle()
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border-radius", "var(--lumo-border-radius-m)");
        return card;
    }

    private HorizontalLayout buildSubAssembliesToolbar() {
        H3 heading = new H3("Sub-Assemblies");
        heading.getStyle().set("margin", "0");

        Button addButton = new Button("Add Sub-Assembly", VaadinIcon.PLUS.create(), e -> openCreateSubAssemblyDialog());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(heading, addButton);
        toolbar.setWidthFull();
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        return toolbar;
    }

    private Grid<SubAssemblySummaryDto> buildSubAssembliesGrid(List<SubAssemblySummaryDto> subAssemblies) {
        Grid<SubAssemblySummaryDto> grid = new Grid<>(SubAssemblySummaryDto.class, false);
        grid.addColumn(SubAssemblySummaryDto::name).setHeader("Name").setSortable(true).setAutoWidth(true);
        grid.addColumn(SubAssemblySummaryDto::description).setHeader("Description").setFlexGrow(1);
        grid.addComponentColumn(this::buildSubAssemblyRowActions)
                .setHeader("Actions")
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.setItems(subAssemblies);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setSizeFull();
        grid.addItemDoubleClickListener(e -> navigateToSubAssembly(e.getItem()));
        return grid;
    }

    private HorizontalLayout buildSubAssemblyRowActions(SubAssemblySummaryDto subAssembly) {
        Button openButton = new Button(
                "Open Steps",
                VaadinIcon.LIST_OL.create(),
                e -> navigateToSubAssembly(subAssembly)
        );
        openButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);

        Button editButton = new Button(VaadinIcon.EDIT.create(), e -> openEditSubAssemblyDialog(subAssembly));
        editButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        editButton.setAriaLabel("Edit " + subAssembly.name());

        Button deleteButton = new Button(VaadinIcon.TRASH.create(), e -> openDeleteSubAssemblyDialog(subAssembly));
        deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        deleteButton.setAriaLabel("Delete " + subAssembly.name());

        HorizontalLayout row = new HorizontalLayout(openButton, editButton, deleteButton);
        row.setSpacing(false);
        row.getStyle().set("gap", "var(--lumo-space-xs)");
        return row;
    }

    private void navigateToSubAssembly(SubAssemblySummaryDto subAssembly) {
        UI.getCurrent().navigate(
                SubAssemblyDetailView.class,
                new RouteParameters(
                        new RouteParam("deviceId", deviceId.toString()),
                        new RouteParam("subassemblyId", subAssembly.id().toString())
                )
        );
    }

    private void openEditDeviceDialog(DeviceDetailDto device) {
        DeviceSummaryDto summary = new DeviceSummaryDto(
                device.id(),
                device.name(),
                device.manufacturer(),
                device.modelNumber()
        );
        new DeviceFormDialog(summary, values -> ViewUtils.runWithErrorNotification(() -> {
            apiClient.updateDevice(
                    deviceId,
                    new UpdateDeviceRequest(values.name(), values.manufacturer(), values.modelNumber())
            );
            UiNotifications.showSuccess("Device updated");
            loadDevice();
        })).open();
    }

    private void openDeleteDeviceDialog(DeviceDetailDto device) {
        new ConfirmDeleteDialog(
                "Delete Device",
                "Delete \"" + device.name() + "\" and all associated repair data?",
                true,
                reason -> ViewUtils.runWithErrorNotification(() -> {
                    DeleteDeviceRequest body = reason != null ? new DeleteDeviceRequest(reason) : null;
                    apiClient.deleteDevice(deviceId, body);
                    UiNotifications.showSuccess("Device deleted");
                    UI.getCurrent().navigate(DevicesView.class);
                })
        ).open();
    }

    private void openCreateSubAssemblyDialog() {
        new SubAssemblyFormDialog(null, values -> ViewUtils.runWithErrorNotification(() -> {
            apiClient.createSubAssembly(deviceId, new CreateSubAssemblyRequest(values.name(), values.description()));
            UiNotifications.showSuccess("Sub-assembly created");
            loadDevice();
        })).open();
    }

    private void openEditSubAssemblyDialog(SubAssemblySummaryDto subAssembly) {
        new SubAssemblyFormDialog(subAssembly, values -> ViewUtils.runWithErrorNotification(() -> {
            apiClient.updateSubAssembly(
                    deviceId,
                    subAssembly.id(),
                    new UpdateSubAssemblyRequest(values.name(), values.description())
            );
            UiNotifications.showSuccess("Sub-assembly updated");
            loadDevice();
        })).open();
    }

    private void openDeleteSubAssemblyDialog(SubAssemblySummaryDto subAssembly) {
        new ConfirmDeleteDialog(
                "Delete Sub-Assembly",
                "Delete \"" + subAssembly.name() + "\" and all of its steps?",
                false,
                ignored -> ViewUtils.runWithErrorNotification(() -> {
                    apiClient.deleteSubAssembly(deviceId, subAssembly.id());
                    UiNotifications.showSuccess("Sub-assembly deleted");
                    loadDevice();
                })
        ).open();
    }

    private static String nonBlankOrFallback(String value, String fallback) {
        return value != null && !value.isBlank() ? value : fallback;
    }
}
