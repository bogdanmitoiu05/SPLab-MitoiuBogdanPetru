package ro.uvt.sp.project.frontend.strategy;

import com.vaadin.flow.component.Component;
import ro.uvt.sp.project.dto.StepComponentResponseDto;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Strategy context that dispatches {@link StepComponentResponseDto} rendering
 * to the matching {@link StepComponentRenderStrategy}.
 */
@org.springframework.stereotype.Component
public class StepComponentRenderer {

    private final Map<Class<? extends StepComponentResponseDto>, StepComponentRenderStrategy<?>> strategiesByType;

    public StepComponentRenderer(List<StepComponentRenderStrategy<?>> strategies) {
        Objects.requireNonNull(strategies, "Strategies list must not be null");
        this.strategiesByType = strategies.stream()
                .collect(Collectors.toUnmodifiableMap(
                        StepComponentRenderStrategy::supportedType,
                        Function.identity()
                ));
    }

    /**
     * Renders the supplied step component using the strategy registered for its runtime type.
     */
    public Component render(StepComponentResponseDto component) {
        Objects.requireNonNull(component, "StepComponentResponseDto must not be null");
        StepComponentRenderStrategy<?> strategy = strategiesByType.get(component.getClass());
        if (strategy == null) {
            throw new IllegalArgumentException(
                    "No render strategy registered for step component type: " + component.getClass().getSimpleName()
            );
        }
        return invokeRender(strategy, component);
    }

    private <T extends StepComponentResponseDto> Component invokeRender(
            StepComponentRenderStrategy<T> strategy,
            StepComponentResponseDto component
    ) {
        return strategy.render(strategy.supportedType().cast(component));
    }
}
