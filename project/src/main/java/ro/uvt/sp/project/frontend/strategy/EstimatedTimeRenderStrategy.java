package ro.uvt.sp.project.frontend.strategy;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import ro.uvt.sp.project.dto.StepComponentResponseDto;

/**
 * Renders {@link StepComponentResponseDto.EstimatedTimeDto} items as duration pills with optional notes.
 */
@org.springframework.stereotype.Component
public class EstimatedTimeRenderStrategy
        implements StepComponentRenderStrategy<StepComponentResponseDto.EstimatedTimeDto> {

    @Override
    public Class<StepComponentResponseDto.EstimatedTimeDto> supportedType() {
        return StepComponentResponseDto.EstimatedTimeDto.class;
    }

    @Override
    public Component render(StepComponentResponseDto.EstimatedTimeDto component) {
        Icon icon = VaadinIcon.CLOCK.create();
        icon.setSize("18px");
        icon.getStyle().set("color", "var(--lumo-primary-text-color)");

        Span duration = new Span("Estimated time: " + component.minutes() + " min");
        duration.getStyle().set("font-weight", "600");

        HorizontalLayout row = new HorizontalLayout(icon, duration);
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setWidthFull();
        row.setPadding(true);
        row.getStyle()
                .set("gap", "var(--lumo-space-s)")
                .set("background", "var(--lumo-primary-color-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)");

        if (component.note() != null && !component.note().isBlank()) {
            Span note = new Span("— " + component.note());
            note.getStyle().set("color", "var(--lumo-secondary-text-color)");
            row.add(note);
        }

        return row;
    }
}
