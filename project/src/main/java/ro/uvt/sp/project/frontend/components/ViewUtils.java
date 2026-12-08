package ro.uvt.sp.project.frontend.components;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import ro.uvt.sp.project.frontend.views.DevicesView;

import java.util.Optional;
import java.util.UUID;

/**
 * Shared UI helpers for routed RepairPro views.
 */
public final class ViewUtils {

    private ViewUtils() {
    }

    /**
     * Parses a UUID parameter from Vaadin {@link RouteParameters}, returning empty if invalid.
     */
    public static Optional<UUID> parseUuid(RouteParameters params, String name) {
        return params.get(name).flatMap(raw -> {
            try {
                return Optional.of(UUID.fromString(raw));
            } catch (IllegalArgumentException ex) {
                return Optional.empty();
            }
        });
    }

    /**
     * Runs an action and displays an error notification if a runtime exception occurs.
     */
    public static void runWithErrorNotification(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            UiNotifications.showError(ex);
        }
    }

    /**
     * Builds a styled breadcrumb bar from alternating components separated by "/".
     */
    public static HorizontalLayout createBreadcrumb(Component... items) {
        HorizontalLayout bar = new HorizontalLayout();
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        bar.setSpacing(false);
        bar.getStyle().set("gap", "var(--lumo-space-xs)");
        bar.getStyle().set("font-size", "var(--lumo-font-size-s)");

        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                Span sep = new Span("/");
                sep.getStyle().set("color", "var(--lumo-tertiary-text-color)");
                bar.add(sep);
            }
            bar.add(items[i]);
        }
        return bar;
    }

    /**
     * Builds an inline error panel with a link back to {@link DevicesView}.
     */
    public static Component createErrorState(String message) {
        Div box = new Div();
        box.setWidthFull();
        box.getStyle()
                .set("padding", "var(--lumo-space-l)")
                .set("background", "var(--lumo-error-color-10pct)")
                .set("border-left", "4px solid var(--lumo-error-color)")
                .set("border-radius", "var(--lumo-border-radius-m)");

        Span text = new Span(message);
        text.getStyle().set("font-weight", "500");

        RouterLink back = new RouterLink("Back to Devices", DevicesView.class);
        VerticalLayout layout = new VerticalLayout(text, back);
        layout.setPadding(false);
        layout.setSpacing(true);
        box.add(layout);
        return box;
    }
}
