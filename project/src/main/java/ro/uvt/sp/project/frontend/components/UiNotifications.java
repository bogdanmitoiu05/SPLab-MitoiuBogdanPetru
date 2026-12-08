package ro.uvt.sp.project.frontend.components;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import ro.uvt.sp.project.frontend.client.ApiClientException;

/**
 * Utility methods for displaying user feedback notifications and formatting API errors.
 */
public final class UiNotifications {

    private UiNotifications() {
    }

    public static void showSuccess(String message) {
        Notification notification = Notification.show(message, 3000, Notification.Position.BOTTOM_END);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    public static void showError(String message) {
        Notification notification = Notification.show(message, 5000, Notification.Position.BOTTOM_END);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    public static void showError(Throwable error) {
        showError(extractMessage(error));
    }

    public static String extractMessage(Throwable error) {
        if (error instanceof ApiClientException apiEx) {
            return "API error (" + apiEx.getStatusCode() + "): " + apiEx.getMessage();
        }
        return error != null && error.getMessage() != null
                ? error.getMessage()
                : "An unexpected error occurred.";
    }
}
