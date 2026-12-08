package ro.uvt.sp.project.frontend.strategy;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.streams.DownloadHandler;
import ro.uvt.sp.project.dto.StepComponentResponseDto;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Optional;

/**
 * Renders {@link StepComponentResponseDto.DiagramProxyDto} items as diagram cards with
 * an image preview when a valid URL or readable local file is provided.
 */
@org.springframework.stereotype.Component
public class DiagramRenderStrategy
        implements StepComponentRenderStrategy<StepComponentResponseDto.DiagramProxyDto> {

    @Override
    public Class<StepComponentResponseDto.DiagramProxyDto> supportedType() {
        return StepComponentResponseDto.DiagramProxyDto.class;
    }

    @Override
    public Component render(StepComponentResponseDto.DiagramProxyDto component) {
        Icon icon = VaadinIcon.PICTURE.create();
        icon.setSize("18px");
        icon.getStyle().set("color", "var(--lumo-secondary-text-color)");

        String altText = component.altText() != null && !component.altText().isBlank()
                ? component.altText()
                : "Repair diagram";

        Span title = new Span("Diagram: " + altText);
        title.getStyle().set("font-weight", "600");

        HorizontalLayout header = new HorizontalLayout(icon, title);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(false);
        header.getStyle().set("gap", "var(--lumo-space-xs)");

        VerticalLayout card = new VerticalLayout(header);
        card.setPadding(true);
        card.setSpacing(false);
        card.setWidthFull();
        card.getStyle()
                .set("gap", "var(--lumo-space-s)")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border", "1px dashed var(--lumo-contrast-30pct)")
                .set("border-radius", "var(--lumo-border-radius-m)");

        String filePath = component.filePath();
        buildPreviewImage(filePath, altText).ifPresentOrElse(
                card::add,
                () -> card.add(buildPlaceholder(filePath))
        );

        if (filePath != null && !filePath.isBlank()) {
            Span pathCaption = new Span("Source: " + filePath);
            pathCaption.getStyle()
                    .set("font-size", "var(--lumo-font-size-xs)")
                    .set("font-family", "monospace")
                    .set("color", "var(--lumo-secondary-text-color)");
            card.add(pathCaption);
        }

        return card;
    }

    private Optional<Image> buildPreviewImage(String filePath, String altText) {
        if (filePath == null || filePath.isBlank()) {
            return Optional.empty();
        }
        String trimmed = filePath.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return Optional.of(styleImage(new Image(trimmed, altText)));
        }
        try {
            Path path = Paths.get(trimmed);
            if (Files.isRegularFile(path) && Files.isReadable(path)) {
                return Optional.of(styleImage(new Image(DownloadHandler.forFile(path.toFile()), altText)));
            }
        } catch (InvalidPathException ignored) {
            return Optional.empty();
        }
        return Optional.empty();
    }

    private static Image styleImage(Image image) {
        image.getStyle()
                .set("max-width", "100%")
                .set("max-height", "320px")
                .set("object-fit", "contain")
                .set("border-radius", "var(--lumo-border-radius-s)");
        return image;
    }

    private static Div buildPlaceholder(String filePath) {
        String message = (filePath == null || filePath.isBlank())
                ? "No diagram file path specified."
                : "Preview unavailable on disk (diagram proxy reference).";
        Span text = new Span(message);
        text.getStyle()
                .set("font-size", "var(--lumo-font-size-s)")
                .set("color", "var(--lumo-secondary-text-color)");

        Div placeholder = new Div(text);
        placeholder.getStyle()
                .set("padding", "var(--lumo-space-s)")
                .set("background", "var(--lumo-base-color)")
                .set("border-radius", "var(--lumo-border-radius-s)");
        return placeholder;
    }
}
