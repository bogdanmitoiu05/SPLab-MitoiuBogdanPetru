package ro.uvt.sp.project.frontend.components;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import ro.uvt.sp.project.dto.CreateStepComponentRequest;
import ro.uvt.sp.project.entities.WarningCallout;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Modal dialog allowing the user to add any {@link CreateStepComponentRequest} subtype to a step.
 */
public class StepComponentFormDialog extends Dialog {

    public enum ComponentKind {
        INSTRUCTION("Instruction"),
        ESTIMATED_TIME("Estimated Time"),
        WARNING_CALLOUT("Warning Callout"),
        DIAGRAM("Diagram");

        private final String label;

        ComponentKind(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    private final Select<ComponentKind> kindSelect = new Select<>();
    private final VerticalLayout dynamicFieldsContainer = new VerticalLayout();

    private final TextArea instructionText = new TextArea("Instruction Text");
    private final IntegerField estimatedMinutes = new IntegerField("Minutes");
    private final TextField estimatedNote = new TextField("Note (optional)");
    private final Select<WarningCallout.Severity> warningSeverity = new Select<>();
    private final TextArea warningMessage = new TextArea("Warning Message");
    private final TextField diagramFilePath = new TextField("File Path or Image URL");
    private final TextField diagramAltText = new TextField("Alt Text / Caption");

    private final Map<ComponentKind, Supplier<Component>> panelFactories = new EnumMap<>(ComponentKind.class);
    private final Map<ComponentKind, Supplier<Optional<CreateStepComponentRequest>>> requestBuilders =
            new EnumMap<>(ComponentKind.class);

    public StepComponentFormDialog(Consumer<CreateStepComponentRequest> onSubmit) {
        setHeaderTitle("Add Step Component");
        configureFields();
        registerPanelsAndBuilders();

        kindSelect.setLabel("Component Type");
        kindSelect.setItems(ComponentKind.values());
        kindSelect.setItemLabelGenerator(ComponentKind::label);
        kindSelect.setValue(ComponentKind.INSTRUCTION);
        kindSelect.setWidthFull();
        kindSelect.addValueChangeListener(e -> refreshDynamicFields(e.getValue()));

        dynamicFieldsContainer.setPadding(false);
        dynamicFieldsContainer.setSpacing(true);
        dynamicFieldsContainer.setWidthFull();

        VerticalLayout body = new VerticalLayout(kindSelect, dynamicFieldsContainer);
        body.setPadding(false);
        body.setWidth("460px");
        add(body);

        refreshDynamicFields(ComponentKind.INSTRUCTION);

        Button cancelButton = new Button("Cancel", e -> close());
        Button addButton = new Button("Add Component", e -> {
            ComponentKind kind = kindSelect.getValue();
            requestBuilders.get(kind).get().ifPresent(req -> {
                close();
                onSubmit.accept(req);
            });
        });
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(cancelButton, addButton);
    }

    private void configureFields() {
        instructionText.setWidthFull();
        instructionText.setMinHeight("110px");
        instructionText.setRequiredIndicatorVisible(true);

        estimatedMinutes.setWidthFull();
        estimatedMinutes.setMin(0);
        estimatedMinutes.setStepButtonsVisible(true);
        estimatedMinutes.setValue(5);
        estimatedMinutes.setRequiredIndicatorVisible(true);

        estimatedNote.setWidthFull();
        estimatedNote.setPlaceholder("e.g. Allow adhesive to soften");

        warningSeverity.setLabel("Severity");
        warningSeverity.setItems(WarningCallout.Severity.values());
        warningSeverity.setValue(WarningCallout.Severity.WARNING);
        warningSeverity.setWidthFull();

        warningMessage.setWidthFull();
        warningMessage.setMinHeight("90px");
        warningMessage.setRequiredIndicatorVisible(true);

        diagramFilePath.setWidthFull();
        diagramFilePath.setPlaceholder("e.g. /diagrams/step1.png or https://...");
        diagramFilePath.setRequiredIndicatorVisible(true);

        diagramAltText.setWidthFull();
        diagramAltText.setPlaceholder("e.g. Back cover screw layout");
    }

    private void registerPanelsAndBuilders() {
        panelFactories.put(ComponentKind.INSTRUCTION, () -> instructionText);
        panelFactories.put(ComponentKind.ESTIMATED_TIME, () -> {
            VerticalLayout layout = new VerticalLayout(estimatedMinutes, estimatedNote);
            layout.setPadding(false);
            layout.setWidthFull();
            return layout;
        });
        panelFactories.put(ComponentKind.WARNING_CALLOUT, () -> {
            VerticalLayout layout = new VerticalLayout(warningSeverity, warningMessage);
            layout.setPadding(false);
            layout.setWidthFull();
            return layout;
        });
        panelFactories.put(ComponentKind.DIAGRAM, () -> {
            VerticalLayout layout = new VerticalLayout(diagramFilePath, diagramAltText);
            layout.setPadding(false);
            layout.setWidthFull();
            return layout;
        });

        requestBuilders.put(ComponentKind.INSTRUCTION, this::buildInstructionRequest);
        requestBuilders.put(ComponentKind.ESTIMATED_TIME, this::buildEstimatedTimeRequest);
        requestBuilders.put(ComponentKind.WARNING_CALLOUT, this::buildWarningRequest);
        requestBuilders.put(ComponentKind.DIAGRAM, this::buildDiagramRequest);
    }

    private void refreshDynamicFields(ComponentKind kind) {
        dynamicFieldsContainer.removeAll();
        if (kind != null && panelFactories.containsKey(kind)) {
            dynamicFieldsContainer.add(panelFactories.get(kind).get());
        }
    }

    private Optional<CreateStepComponentRequest> buildInstructionRequest() {
        String text = instructionText.getValue().trim();
        if (text.isEmpty()) {
            instructionText.setInvalid(true);
            instructionText.setErrorMessage("Instruction text is required");
            return Optional.empty();
        }
        instructionText.setInvalid(false);
        return Optional.of(new CreateStepComponentRequest.InstructionRequest(text));
    }

    private Optional<CreateStepComponentRequest> buildEstimatedTimeRequest() {
        Integer minutes = estimatedMinutes.getValue();
        if (minutes == null || minutes < 0) {
            estimatedMinutes.setInvalid(true);
            estimatedMinutes.setErrorMessage("Minutes must be 0 or greater");
            return Optional.empty();
        }
        estimatedMinutes.setInvalid(false);
        String note = estimatedNote.getValue().trim();
        return Optional.of(new CreateStepComponentRequest.EstimatedTimeRequest(
                minutes,
                note.isEmpty() ? null : note
        ));
    }

    private Optional<CreateStepComponentRequest> buildWarningRequest() {
        String message = warningMessage.getValue().trim();
        if (message.isEmpty()) {
            warningMessage.setInvalid(true);
            warningMessage.setErrorMessage("Warning message is required");
            return Optional.empty();
        }
        warningMessage.setInvalid(false);
        WarningCallout.Severity severity = warningSeverity.getValue() != null
                ? warningSeverity.getValue()
                : WarningCallout.Severity.WARNING;
        return Optional.of(new CreateStepComponentRequest.WarningCalloutRequest(severity, message));
    }

    private Optional<CreateStepComponentRequest> buildDiagramRequest() {
        String path = diagramFilePath.getValue().trim();
        if (path.isEmpty()) {
            diagramFilePath.setInvalid(true);
            diagramFilePath.setErrorMessage("File path or URL is required");
            return Optional.empty();
        }
        diagramFilePath.setInvalid(false);
        String alt = diagramAltText.getValue().trim();
        return Optional.of(new CreateStepComponentRequest.DiagramProxyRequest(
                path,
                alt.isEmpty() ? null : alt
        ));
    }
}
