package ro.uvt.sp.project.frontend.components;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import ro.uvt.sp.project.dto.DeviceSummaryDto;

import java.util.function.Consumer;

/**
 * Modal dialog for creating or editing a device.
 */
public class DeviceFormDialog extends Dialog {

    public record Values(String name, String manufacturer, String modelNumber) {
    }

    public DeviceFormDialog(DeviceSummaryDto existing, Consumer<Values> onSubmit) {
        boolean isEdit = existing != null;
        setHeaderTitle(isEdit ? "Edit Device" : "New Device");

        TextField nameField = new TextField("Device Name");
        nameField.setRequiredIndicatorVisible(true);
        nameField.setWidthFull();

        TextField manufacturerField = new TextField("Manufacturer");
        manufacturerField.setWidthFull();

        TextField modelNumberField = new TextField("Model Number");
        modelNumberField.setWidthFull();

        if (isEdit) {
            nameField.setValue(nullToEmpty(existing.name()));
            manufacturerField.setValue(nullToEmpty(existing.manufacturer()));
            modelNumberField.setValue(nullToEmpty(existing.modelNumber()));
        }

        FormLayout form = new FormLayout(nameField, manufacturerField, modelNumberField);
        form.setWidth("420px");
        add(form);

        Button cancelButton = new Button("Cancel", e -> close());
        Button saveButton = new Button(isEdit ? "Save Changes" : "Create Device", e -> {
            String name = nameField.getValue().trim();
            if (name.isEmpty()) {
                nameField.setInvalid(true);
                nameField.setErrorMessage("Device name is required");
                return;
            }
            nameField.setInvalid(false);
            close();
            onSubmit.accept(new Values(
                    name,
                    manufacturerField.getValue().trim(),
                    modelNumberField.getValue().trim()
            ));
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        getFooter().add(cancelButton, saveButton);
    }

    private static String nullToEmpty(String value) {
        return value != null ? value : "";
    }
}
