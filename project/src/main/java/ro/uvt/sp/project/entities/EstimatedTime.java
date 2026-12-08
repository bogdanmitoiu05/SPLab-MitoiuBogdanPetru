package ro.uvt.sp.project.entities;

import jakarta.persistence.Entity;

@Entity
public class EstimatedTime extends Component {

    private int minutes;
    private String note;

    public EstimatedTime() {
    }

    public EstimatedTime(int minutes) {
        setMinutes(minutes);
    }

    public EstimatedTime(int minutes, String note) {
        setMinutes(minutes);
        this.note = note;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setMinutes(int minutes) {
        if (minutes < 0) {
            throw new IllegalArgumentException("Estimated time in minutes cannot be negative");
        }
        this.minutes = minutes;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    @Override
    public void print() {
        System.out.println("      Estimated time: " + minutes + " min"
                + (note != null && !note.isBlank() ? " (" + note + ")" : ""));
    }
}
