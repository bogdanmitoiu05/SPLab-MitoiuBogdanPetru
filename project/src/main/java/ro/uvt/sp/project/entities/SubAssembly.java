package ro.uvt.sp.project.entities;

import jakarta.persistence.Entity;

@Entity
public class SubAssembly extends ComponentContainer {

    private String name;
    private String description;

    public SubAssembly() {
    }

    public SubAssembly(String name) {
        this.name = name;
    }

    public SubAssembly(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    protected void beforePrint() {
        StringBuilder sb = new StringBuilder("  SubAssembly: ").append(name != null ? name : "Unnamed");
        if (description != null && !description.isBlank()) {
            sb.append(" - ").append(description);
        }
        System.out.println(sb);
    }
}
