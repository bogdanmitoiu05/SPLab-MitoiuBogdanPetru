package ro.uvt.sp.project.frontend.components;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import ro.uvt.sp.project.dto.CreateStepRequest;

import java.util.function.Consumer;

/**
 * Modal dialog for creating a new repair step inside a sub-assembly.
 */
public class StepFormDialog extends Dialog {

    public StepFormDialog(int suggestedStepNumber, Consumer<CreateStepRequest> onSubmit) {
        setHeaderTitle("Add Repair Step");

        IntegerField stepNumberField = new IntegerField("Step Number");
        stepNumberField.setMin(1);
        stepNumberField.setStepButtonsVisible(true);
        stepNumberField.setValue(Math.max(1, suggestedStepNumber));
        stepNumberField.setRequiredIndicatorVisible(true);
        stepNumberField.setWidthFull();

        TextField titleField = new TextField("Step Title");
        titleField.setRequiredIndicatorVisible(true);
        titleField.setPlaceholder("e.g. Disconnect battery flex cable");
        titleField.setWidthFull();

        FormLayout form = new FormLayout(stepNumberField, titleField);
        form.setWidth("420px");
        add(form);

        Button cancelButton = new Button("Cancel", e -> close());
        Button saveButton = new Button("Create Step", e -> {
            Integer number = stepNumberField.getValue();
            if (number == null || number < 1) {
                stepNumberField.setInvalid(true);
                stepNumberField.setErrorMessage("Step number must be at least 1");
                return;
            }
            stepNumberField.setInvalid(false);

            String title = titleField.getValue().trim();
            if (title.isEmpty()) {
                titleField.setInvalid(true);
                titleField.setErrorMessage("Step title is required");
                return;
            }
            titleField.setInvalid(false);

            close();
            onSubmit.accept(new CreateStepRequest(number, title));
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        getFooter().add(cancelButton, saveButton);
    }
}
