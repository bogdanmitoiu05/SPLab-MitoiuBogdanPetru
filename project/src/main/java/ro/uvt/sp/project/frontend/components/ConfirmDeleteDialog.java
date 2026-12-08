package ro.uvt.sp.project.frontend.components;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;

import java.util.function.Consumer;

/**
 * Confirmation dialog for delete operations, optionally collecting a deletion reason.
 */
public class ConfirmDeleteDialog extends Dialog {

    public ConfirmDeleteDialog(
            String title,
            String message,
            boolean collectReason,
            Consumer<String> onConfirm
    ) {
        setHeaderTitle(title);

        Paragraph description = new Paragraph(message);
        description.getStyle().set("margin", "0");

        VerticalLayout content = new VerticalLayout(description);
        content.setPadding(false);
        content.setWidth("420px");

        TextField reasonField = new TextField("Reason (optional)");
        reasonField.setWidthFull();
        if (collectReason) {
            reasonField.setPlaceholder("e.g. Discontinued");
            content.add(reasonField);
        }

        add(content);

        Button cancelButton = new Button("Cancel", e -> close());
        Button deleteButton = new Button("Delete", e -> {
            String reason = collectReason ? trimToNull(reasonField.getValue()) : null;
            close();
            onConfirm.accept(reason);
        });
        deleteButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);

        getFooter().add(cancelButton, deleteButton);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
