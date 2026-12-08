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

/**
 * Renders {@link StepComponentResponseDto.InstructionDto} items as formatted instruction blocks.
 */
@org.springframework.stereotype.Component
public class InstructionRenderStrategy
        implements StepComponentRenderStrategy<StepComponentResponseDto.InstructionDto> {

    @Override
    public Class<StepComponentResponseDto.InstructionDto> supportedType() {
        return StepComponentResponseDto.InstructionDto.class;
    }

    @Override
    public Component render(StepComponentResponseDto.InstructionDto component) {
        Icon icon = VaadinIcon.CLIPBOARD_TEXT.create();
        icon.setSize("18px");
        icon.getStyle().set("color", "var(--lumo-primary-color)");

        Span label = new Span("Instruction");
        label.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("font-weight", "600")
                .set("text-transform", "uppercase")
                .set("letter-spacing", "0.04em")
                .set("color", "var(--lumo-primary-text-color)");

        HorizontalLayout header = new HorizontalLayout(icon, label);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(false);
        header.getStyle().set("gap", "var(--lumo-space-xs)");

        String text = component.text() != null && !component.text().isBlank()
                ? component.text()
                : "(Empty instruction)";
        Paragraph body = new Paragraph(text);
        body.getStyle()
                .set("margin", "0")
                .set("white-space", "pre-wrap")
                .set("line-height", "1.5");

        VerticalLayout card = new VerticalLayout(header, body);
        card.setPadding(true);
        card.setSpacing(false);
        card.setWidthFull();
        card.getStyle()
                .set("gap", "var(--lumo-space-xs)")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border-left", "3px solid var(--lumo-primary-color)")
                .set("border-radius", "var(--lumo-border-radius-m)");
        return card;
    }
}
