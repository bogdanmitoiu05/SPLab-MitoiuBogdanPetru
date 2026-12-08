package ro.uvt.sp.project.frontend.views;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import ro.uvt.sp.project.dto.DeviceDetailDto;
import ro.uvt.sp.project.dto.StepComponentResponseDto;
import ro.uvt.sp.project.dto.StepSummaryDto;
import ro.uvt.sp.project.dto.SubAssemblyDetailDto;
import ro.uvt.sp.project.dto.SubAssemblySummaryDto;
import ro.uvt.sp.project.dto.UpdateSubAssemblyRequest;
import ro.uvt.sp.project.frontend.client.RepairManualApiClient;
import ro.uvt.sp.project.frontend.components.ConfirmDeleteDialog;
import ro.uvt.sp.project.frontend.components.StepComponentFormDialog;
import ro.uvt.sp.project.frontend.components.StepFormDialog;
import ro.uvt.sp.project.frontend.components.SubAssemblyFormDialog;
import ro.uvt.sp.project.frontend.components.UiNotifications;
import ro.uvt.sp.project.frontend.components.ViewUtils;
import ro.uvt.sp.project.frontend.layout.MainLayout;
import ro.uvt.sp.project.frontend.strategy.StepComponentRenderer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Sub-assembly manual view rendering ordered repair steps and their polymorphic components
 * via {@link StepComponentRenderer}.
 */
@Route(value = "devices/:deviceId/subassemblies/:subassemblyId", layout = MainLayout.class)
@PageTitle("RepairPro — Repair Steps")
public class SubAssemblyDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final RepairManualApiClient apiClient;
    private final StepComponentRenderer componentRenderer;

    private UUID deviceId;
    private UUID subassemblyId;

    public SubAssemblyDetailView(
            RepairManualApiClient apiClient,
            StepComponentRenderer componentRenderer
    ) {
        this.apiClient = apiClient;
        this.componentRenderer = componentRenderer;
        setWidthFull();
        setPadding(true);
        setSpacing(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Optional<UUID> parsedDeviceId = ViewUtils.parseUuid(event.getRouteParameters(), "deviceId");
        Optional<UUID> parsedSubAssemblyId = ViewUtils.parseUuid(event.getRouteParameters(), "subassemblyId");
        if (parsedDeviceId.isEmpty() || parsedSubAssemblyId.isEmpty()) {
            removeAll();
            add(ViewUtils.createErrorState("Invalid device or sub-assembly identifier."));
            return;
        }
        this.deviceId = parsedDeviceId.get();
        this.subassemblyId = parsedSubAssemblyId.get();
        loadSubAssembly();
    }

    private void loadSubAssembly() {
        removeAll();
        try {
            DeviceDetailDto device = apiClient.getDevice(deviceId);
            SubAssemblyDetailDto subAssembly = apiClient.getSubAssembly(deviceId, subassemblyId);
            List<StepSummaryDto> steps = apiClient.getSteps(deviceId, subassemblyId);
            renderContent(device, subAssembly, steps);
        } catch (RuntimeException ex) {
            add(ViewUtils.createErrorState(UiNotifications.extractMessage(ex)));
        }
    }

    private void renderContent(
            DeviceDetailDto device,
            SubAssemblyDetailDto subAssembly,
            List<StepSummaryDto> steps
    ) {
        RouterLink devicesLink = new RouterLink("Devices", DevicesView.class);
        RouterLink deviceLink = new RouterLink(
                device.name(),
                DeviceDetailView.class,
                new RouteParameters("deviceId", deviceId.toString())
        );

        add(ViewUtils.createBreadcrumb(devicesLink, deviceLink, new Span(subAssembly.name())));
        add(buildSubAssemblyHeader(subAssembly));
        add(buildStepsToolbar(steps));

        if (steps.isEmpty()) {
            Paragraph empty = new Paragraph("No repair steps yet. Click \"Add Step\" to create the first step.");
            empty.getStyle().set("color", "var(--lumo-secondary-text-color)");
            add(empty);
            return;
        }

        for (StepSummaryDto step : steps) {
            add(buildStepCard(step));
        }
    }

    private VerticalLayout buildSubAssemblyHeader(SubAssemblyDetailDto subAssembly) {
        H2 title = new H2(subAssembly.name());
        title.getStyle().set("margin", "0");

        String desc = subAssembly.description() != null && !subAssembly.description().isBlank()
                ? subAssembly.description()
                : "No description provided.";
        Paragraph description = new Paragraph(desc);
        description.getStyle()
                .set("margin", "0")
                .set("color", "var(--lumo-secondary-text-color)");

        VerticalLayout info = new VerticalLayout(title, description);
        info.setPadding(false);
        info.setSpacing(false);
        info.getStyle().set("gap", "var(--lumo-space-xs)");

        Button editButton = new Button("Edit Sub-Assembly", VaadinIcon.EDIT.create(),
                e -> openEditSubAssemblyDialog(subAssembly));
        Button deleteButton = new Button("Delete Sub-Assembly", VaadinIcon.TRASH.create(),
                e -> openDeleteSubAssemblyDialog(subAssembly));
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);

        HorizontalLayout topRow = new HorizontalLayout(info, new HorizontalLayout(editButton, deleteButton));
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

    private HorizontalLayout buildStepsToolbar(List<StepSummaryDto> steps) {
        H3 heading = new H3("Repair Steps");
        heading.getStyle().set("margin", "0");

        int nextStepNumber = steps.stream()
                .mapToInt(StepSummaryDto::stepNumber)
                .max()
                .orElse(0) + 1;

        Button addStepButton = new Button("Add Step", VaadinIcon.PLUS.create(),
                e -> openCreateStepDialog(nextStepNumber));
        addStepButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(heading, addStepButton);
        toolbar.setWidthFull();
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        return toolbar;
    }

    private VerticalLayout buildStepCard(StepSummaryDto step) {
        Span badge = new Span("Step " + step.stepNumber());
        badge.getStyle()
                .set("padding", "2px 10px")
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("font-weight", "700")
                .set("border-radius", "var(--lumo-border-radius-pill)")
                .set("background", "var(--lumo-primary-color)")
                .set("color", "var(--lumo-primary-contrast-color)");

        H3 stepTitle = new H3(step.title() != null ? step.title() : "");
        stepTitle.getStyle().set("margin", "0");

        HorizontalLayout titleGroup = new HorizontalLayout(badge, stepTitle);
        titleGroup.setAlignItems(FlexComponent.Alignment.CENTER);

        Button addComponentButton = new Button("Add Component", VaadinIcon.PLUS.create(),
                e -> openAddComponentDialog(step));
        addComponentButton.addThemeVariants(ButtonVariant.LUMO_SMALL);

        Button deleteStepButton = new Button(VaadinIcon.TRASH.create(),
                e -> openDeleteStepDialog(step));
        deleteStepButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        deleteStepButton.setAriaLabel("Delete step " + step.stepNumber());

        HorizontalLayout cardHeader = new HorizontalLayout(
                titleGroup,
                new HorizontalLayout(addComponentButton, deleteStepButton)
        );
        cardHeader.setWidthFull();
        cardHeader.setAlignItems(FlexComponent.Alignment.CENTER);
        cardHeader.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        VerticalLayout componentsLayout = new VerticalLayout();
        componentsLayout.setPadding(false);
        componentsLayout.setWidthFull();
        componentsLayout.getStyle().set("gap", "var(--lumo-space-s)");

        List<StepComponentResponseDto> components = apiClient.getStepComponents(deviceId, subassemblyId, step.id());
        if (components.isEmpty()) {
            Span empty = new Span("No components added to this step yet.");
            empty.getStyle()
                    .set("font-size", "var(--lumo-font-size-s)")
                    .set("color", "var(--lumo-secondary-text-color)");
            componentsLayout.add(empty);
        } else {
            for (StepComponentResponseDto dto : components) {
                componentsLayout.add(buildComponentRow(step, dto));
            }
        }

        VerticalLayout card = new VerticalLayout(cardHeader, componentsLayout);
        card.setWidthFull();
        card.setPadding(true);
        card.getStyle()
                .set("gap", "var(--lumo-space-m)")
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("background", "var(--lumo-base-color)");
        return card;
    }

    private HorizontalLayout buildComponentRow(StepSummaryDto step, StepComponentResponseDto dto) {
        Component rendered = componentRenderer.render(dto);

        Button removeButton = new Button(VaadinIcon.CLOSE_SMALL.create(),
                e -> openRemoveComponentDialog(step, dto));
        removeButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        removeButton.setAriaLabel("Remove component");

        HorizontalLayout row = new HorizontalLayout(rendered, removeButton);
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.START);
        row.setFlexGrow(1, rendered);
        return row;
    }

    private void openEditSubAssemblyDialog(SubAssemblyDetailDto subAssembly) {
        SubAssemblySummaryDto summary = new SubAssemblySummaryDto(
                subAssembly.id(),
                subAssembly.name(),
                subAssembly.description()
        );
        new SubAssemblyFormDialog(summary, values -> ViewUtils.runWithErrorNotification(() -> {
            apiClient.updateSubAssembly(
                    deviceId,
                    subassemblyId,
                    new UpdateSubAssemblyRequest(values.name(), values.description())
            );
            UiNotifications.showSuccess("Sub-assembly updated");
            loadSubAssembly();
        })).open();
    }

    private void openDeleteSubAssemblyDialog(SubAssemblyDetailDto subAssembly) {
        new ConfirmDeleteDialog(
                "Delete Sub-Assembly",
                "Delete \"" + subAssembly.name() + "\" and all of its steps?",
                false,
                ignored -> ViewUtils.runWithErrorNotification(() -> {
                    apiClient.deleteSubAssembly(deviceId, subassemblyId);
                    UiNotifications.showSuccess("Sub-assembly deleted");
                    UI.getCurrent().navigate(
                            DeviceDetailView.class,
                            new RouteParameters("deviceId", deviceId.toString())
                    );
                })
        ).open();
    }

    private void openCreateStepDialog(int suggestedStepNumber) {
        new StepFormDialog(suggestedStepNumber, req -> ViewUtils.runWithErrorNotification(() -> {
            apiClient.createStep(deviceId, subassemblyId, req);
            UiNotifications.showSuccess("Step created");
            loadSubAssembly();
        })).open();
    }

    private void openDeleteStepDialog(StepSummaryDto step) {
        new ConfirmDeleteDialog(
                "Delete Step",
                "Delete Step " + step.stepNumber() + " (\"" + step.title() + "\") and all of its components?",
                false,
                ignored -> ViewUtils.runWithErrorNotification(() -> {
                    apiClient.deleteStep(deviceId, subassemblyId, step.id());
                    UiNotifications.showSuccess("Step deleted");
                    loadSubAssembly();
                })
        ).open();
    }

    private void openAddComponentDialog(StepSummaryDto step) {
        new StepComponentFormDialog(req -> ViewUtils.runWithErrorNotification(() -> {
            apiClient.addComponentToStep(deviceId, subassemblyId, step.id(), req);
            UiNotifications.showSuccess("Component added");
            loadSubAssembly();
        })).open();
    }

    private void openRemoveComponentDialog(StepSummaryDto step, StepComponentResponseDto component) {
        new ConfirmDeleteDialog(
                "Remove Component",
                "Remove this component from Step " + step.stepNumber() + "?",
                false,
                ignored -> ViewUtils.runWithErrorNotification(() -> {
                    apiClient.removeComponentFromStep(deviceId, subassemblyId, step.id(), component.id());
                    UiNotifications.showSuccess("Component removed");
                    loadSubAssembly();
                })
        ).open();
    }
}
