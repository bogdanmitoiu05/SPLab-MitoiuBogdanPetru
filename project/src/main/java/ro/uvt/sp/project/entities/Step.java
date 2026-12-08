package ro.uvt.sp.project.entities;

import jakarta.persistence.Entity;

@Entity
public class Step extends ComponentContainer {

    private int stepNumber;
    private String title;

    public Step() {
    }

    public Step(String title) {
        this.title = title;
    }

    public Step(int stepNumber, String title) {
        this.stepNumber = stepNumber;
        this.title = title;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public void setStepNumber(int stepNumber) {
        this.stepNumber = stepNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    protected void beforePrint() {
        String prefix = stepNumber > 0 ? "Step " + stepNumber + ": " : "Step: ";
        System.out.println("    " + prefix + (title != null ? title : ""));
    }
}
