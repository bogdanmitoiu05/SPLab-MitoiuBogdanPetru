package ro.uvt.sp.project.frontend.strategy;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import ro.uvt.sp.project.dto.StepComponentResponseDto;
import ro.uvt.sp.project.entities.WarningCallout;

import java.util.EnumMap;
import java.util.Map;

/**
 * Renders {@link StepComponentResponseDto.WarningCalloutDto} items as severity-styled callout banners.
 */
@org.springframework.stereotype.Component
public class WarningCalloutRenderStrategy
        implements StepComponentRenderStrategy<StepComponentResponseDto.WarningCalloutDto> {

    private record SeverityStyle(VaadinIcon icon, String accentColor, String backgroundColor) {
    }

    private static final Map<WarningCallout.Severity, SeverityStyle> SEVERITY_STYLES = buildStyles();

    private static Map<WarningCallout.Severity, SeverityStyle> buildStyles() {
        EnumMap<WarningCallout.Severity, SeverityStyle> styles = new EnumMap<>(WarningCallout.Severity.class);
        styles.put(WarningCallout.Severity.INFO,
                new SeverityStyle(VaadinIcon.INFO_CIRCLE, "#0284c7", "rgba(2, 132, 199, 0.10)"));
        styles.put(WarningCallout.Severity.CAUTION,
                new SeverityStyle(VaadinIcon.EXCLAMATION_CIRCLE, "#ca8a04", "rgba(202, 138, 4, 0.12)"));
        styles.put(WarningCallout.Severity.WARNING,
                new SeverityStyle(VaadinIcon.WARNING, "#ea580c", "rgba(234, 88, 12, 0.12)"));
        styles.put(WarningCallout.Severity.DANGER,
                new SeverityStyle(VaadinIcon.BOLT, "#dc2626", "rgba(220, 38, 38, 0.12)"));
        return styles;
    }

    @Override
    public Class<StepComponentResponseDto.WarningCalloutDto> supportedType() {
        return StepComponentResponseDto.WarningCalloutDto.class;
    }

    @Override
    public Component render(StepComponentResponseDto.WarningCalloutDto component) {
        WarningCallout.Severity severity = component.severity() != null
                ? component.severity()
                : WarningCallout.Severity.WARNING;
        SeverityStyle style = SEVERITY_STYLES.get(severity);

        Icon icon = style.icon().create();
        icon.setSize("18px");
        icon.getStyle().set("color", style.accentColor());

        Span badge = new Span(severity.name());
        badge.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("font-weight", "700")
                .set("letter-spacing", "0.05em")
                .set("color", style.accentColor());

        HorizontalLayout header = new HorizontalLayout(icon, badge);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(false);
        header.getStyle().set("gap", "var(--lumo-space-xs)");

        String message = component.message() != null && !component.message().isBlank()
                ? component.message()
                : "(No warning message)";
        Paragraph body = new Paragraph(message);
        body.getStyle()
                .set("margin", "0")
                .set("white-space", "pre-wrap");

        VerticalLayout callout = new VerticalLayout(header, body);
        callout.setPadding(true);
        callout.setSpacing(false);
        callout.setWidthFull();
        callout.getStyle()
                .set("gap", "var(--lumo-space-xs)")
                .set("background", style.backgroundColor())
                .set("border-left", "4px solid " + style.accentColor())
                .set("border-radius", "var(--lumo-border-radius-m)");
        return callout;
    }
}
