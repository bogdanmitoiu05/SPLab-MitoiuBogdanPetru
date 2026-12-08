package ro.uvt.sp.project.frontend.components;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import ro.uvt.sp.project.dto.SubAssemblySummaryDto;

import java.util.function.Consumer;

/**
 * Modal dialog for creating or editing a sub-assembly.
 */
public class SubAssemblyFormDialog extends Dialog {

    public record Values(String name, String description) {
    }

    public SubAssemblyFormDialog(SubAssemblySummaryDto existing, Consumer<Values> onSubmit) {
        boolean isEdit = existing != null;
        setHeaderTitle(isEdit ? "Edit Sub-Assembly" : "New Sub-Assembly");

        TextField nameField = new TextField("Sub-Assembly Name");
        nameField.setRequiredIndicatorVisible(true);
        nameField.setWidthFull();

        TextArea descriptionField = new TextArea("Description");
        descriptionField.setWidthFull();
        descriptionField.setMinHeight("100px");

        if (isEdit) {
            nameField.setValue(existing.name() != null ? existing.name() : "");
            descriptionField.setValue(existing.description() != null ? existing.description() : "");
        }

        FormLayout form = new FormLayout(nameField, descriptionField);
        form.setWidth("420px");
        add(form);

        Button cancelButton = new Button("Cancel", e -> close());
        Button saveButton = new Button(isEdit ? "Save Changes" : "Create Sub-Assembly", e -> {
            String name = nameField.getValue().trim();
            if (name.isEmpty()) {
                nameField.setInvalid(true);
                nameField.setErrorMessage("Sub-assembly name is required");
                return;
            }
            nameField.setInvalid(false);
            close();
            onSubmit.accept(new Values(name, descriptionField.getValue().trim()));
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        getFooter().add(cancelButton, saveButton);
    }
}
