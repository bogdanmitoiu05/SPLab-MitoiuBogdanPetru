package ro.uvt.sp.project.frontend.views;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import ro.uvt.sp.project.dto.CreateDeviceRequest;
import ro.uvt.sp.project.dto.DeleteDeviceRequest;
import ro.uvt.sp.project.dto.DeviceSummaryDto;
import ro.uvt.sp.project.dto.UpdateDeviceRequest;
import ro.uvt.sp.project.frontend.client.RepairManualApiClient;
import ro.uvt.sp.project.frontend.components.ConfirmDeleteDialog;
import ro.uvt.sp.project.frontend.components.DeviceFormDialog;
import ro.uvt.sp.project.frontend.components.UiNotifications;
import ro.uvt.sp.project.frontend.components.ViewUtils;
import ro.uvt.sp.project.frontend.layout.MainLayout;

import java.util.List;
import java.util.Locale;

/**
 * Landing view listing all devices with search, create, edit, delete, and manual navigation.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("RepairPro — Devices")
public class DevicesView extends VerticalLayout {

    private final RepairManualApiClient apiClient;
    private final Grid<DeviceSummaryDto> grid = new Grid<>(DeviceSummaryDto.class, false);
    private final TextField searchField = new TextField();

    private List<DeviceSummaryDto> allDevices = List.of();

    public DevicesView(RepairManualApiClient apiClient) {
        this.apiClient = apiClient;
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(buildToolbar(), configureGrid());
        refreshDevices();
    }

    private HorizontalLayout buildToolbar() {
        H2 heading = new H2("Devices");
        heading.getStyle().set("margin", "0");

        searchField.setPlaceholder("Filter by name, manufacturer, or model...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setWidth("320px");
        searchField.setValueChangeMode(ValueChangeMode.EAGER);
        searchField.addValueChangeListener(e -> applyFilter());

        Button refreshButton = new Button("Refresh", VaadinIcon.REFRESH.create(), e -> refreshDevices());

        Button newDeviceButton = new Button("New Device", VaadinIcon.PLUS.create(), e -> openCreateDialog());
        newDeviceButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout actions = new HorizontalLayout(searchField, refreshButton, newDeviceButton);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout toolbar = new HorizontalLayout(heading, actions);
        toolbar.setWidthFull();
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        return toolbar;
    }

    private Grid<DeviceSummaryDto> configureGrid() {
        grid.addColumn(DeviceSummaryDto::name).setHeader("Name").setSortable(true).setAutoWidth(true);
        grid.addColumn(DeviceSummaryDto::manufacturer).setHeader("Manufacturer").setSortable(true).setAutoWidth(true);
        grid.addColumn(DeviceSummaryDto::modelNumber).setHeader("Model Number").setSortable(true).setAutoWidth(true);
        grid.addComponentColumn(this::buildRowActions).setHeader("Actions").setAutoWidth(true).setFlexGrow(0);

        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setSizeFull();
        grid.addItemDoubleClickListener(event -> navigateToDevice(event.getItem()));
        return grid;
    }

    private HorizontalLayout buildRowActions(DeviceSummaryDto device) {
        Button openButton = new Button("Open", VaadinIcon.FOLDER_OPEN.create(), e -> navigateToDevice(device));
        openButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);

        Button editButton = new Button(VaadinIcon.EDIT.create(), e -> openEditDialog(device));
        editButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        editButton.setAriaLabel("Edit " + device.name());

        Button deleteButton = new Button(VaadinIcon.TRASH.create(), e -> openDeleteDialog(device));
        deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        deleteButton.setAriaLabel("Delete " + device.name());

        HorizontalLayout row = new HorizontalLayout(openButton, editButton, deleteButton);
        row.setSpacing(false);
        row.getStyle().set("gap", "var(--lumo-space-xs)");
        return row;
    }

    private void refreshDevices() {
        ViewUtils.runWithErrorNotification(() -> {
            allDevices = apiClient.getAllDevices();
            applyFilter();
        });
    }

    private void applyFilter() {
        String term = searchField.getValue() != null
                ? searchField.getValue().trim().toLowerCase(Locale.ROOT)
                : "";
        if (term.isEmpty()) {
            grid.setItems(allDevices);
            return;
        }
        grid.setItems(allDevices.stream()
                .filter(d -> matches(d.name(), term)
                        || matches(d.manufacturer(), term)
                        || matches(d.modelNumber(), term))
                .toList());
    }

    private static boolean matches(String value, String term) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(term);
    }

    private void navigateToDevice(DeviceSummaryDto device) {
        UI.getCurrent().navigate(
                DeviceDetailView.class,
                new RouteParameters("deviceId", device.id().toString())
        );
    }

    private void openCreateDialog() {
        new DeviceFormDialog(null, values -> ViewUtils.runWithErrorNotification(() -> {
            apiClient.createDevice(new CreateDeviceRequest(values.name(), values.manufacturer(), values.modelNumber()));
            UiNotifications.showSuccess("Device created");
            refreshDevices();
        })).open();
    }

    private void openEditDialog(DeviceSummaryDto device) {
        new DeviceFormDialog(device, values -> ViewUtils.runWithErrorNotification(() -> {
            apiClient.updateDevice(
                    device.id(),
                    new UpdateDeviceRequest(values.name(), values.manufacturer(), values.modelNumber())
            );
            UiNotifications.showSuccess("Device updated");
            refreshDevices();
        })).open();
    }

    private void openDeleteDialog(DeviceSummaryDto device) {
        new ConfirmDeleteDialog(
                "Delete Device",
                "Delete \"" + device.name() + "\" and all of its sub-assemblies and steps?",
                true,
                reason -> ViewUtils.runWithErrorNotification(() -> {
                    DeleteDeviceRequest body = reason != null ? new DeleteDeviceRequest(reason) : null;
                    apiClient.deleteDevice(device.id(), body);
                    UiNotifications.showSuccess("Device deleted");
                    refreshDevices();
                })
        ).open();
    }
}
