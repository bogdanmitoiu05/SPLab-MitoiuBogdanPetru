package ro.uvt.sp.project.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "DEVICES")
public class Device extends ComponentContainer {

    private String name;
    private String manufacturer;
    private String modelNumber;

    public Device() {
    }

    public Device(String name) {
        this.name = name;
    }

    public Device(String name, String manufacturer, String modelNumber) {
        this.name = name;
        this.manufacturer = manufacturer;
        this.modelNumber = modelNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getModelNumber() {
        return modelNumber;
    }

    public void setModelNumber(String modelNumber) {
        this.modelNumber = modelNumber;
    }

    @Override
    protected void beforePrint() {
        StringBuilder sb = new StringBuilder("Device: ").append(name != null ? name : "Unnamed");
        if (manufacturer != null && !manufacturer.isBlank()) {
            sb.append(" | Manufacturer: ").append(manufacturer);
        }
        if (modelNumber != null && !modelNumber.isBlank()) {
            sb.append(" | Model: ").append(modelNumber);
        }
        System.out.println(sb);
    }
}
