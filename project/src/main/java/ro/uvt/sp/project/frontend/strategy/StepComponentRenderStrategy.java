package ro.uvt.sp.project.frontend.strategy;

import com.vaadin.flow.component.Component;
import ro.uvt.sp.project.dto.StepComponentResponseDto;

/**
 * Strategy interface for rendering a specific {@link StepComponentResponseDto} subtype
 * into a Vaadin UI {@link Component}.
 *
 * @param <T> the concrete DTO subtype handled by this strategy
 */
public interface StepComponentRenderStrategy<T extends StepComponentResponseDto> {

    /**
     * Returns the concrete {@link StepComponentResponseDto} class handled by this strategy.
     */
    Class<T> supportedType();

    /**
     * Builds the Vaadin UI representation for the supplied component DTO.
     */
    Component render(T component);
}
