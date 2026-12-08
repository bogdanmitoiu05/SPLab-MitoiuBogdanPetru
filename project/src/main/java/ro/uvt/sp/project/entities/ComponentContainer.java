package ro.uvt.sp.project.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
public abstract class ComponentContainer extends Component {

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "parent_id")
    protected List<Component> components = new ArrayList<>();

    protected ComponentContainer() {
    }

    @Override
    public final void print() {
        beforePrint();
        for (Component component : components) {
            component.print();
        }
        afterPrint();
    }

    protected void beforePrint() {
    }

    protected void afterPrint() {
    }

    public void add(Component component) {
        Objects.requireNonNull(component, "Component must not be null");
        if (component == this) {
            throw new IllegalArgumentException("A component container cannot contain itself");
        }
        components.add(component);
    }

    public void remove(Component component) {
        components.remove(component);
    }

    public Component get(int index) {
        return components.get(index);
    }

    public List<Component> getComponents() {
        return Collections.unmodifiableList(components);
    }
}
