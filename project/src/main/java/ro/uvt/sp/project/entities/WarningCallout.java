package ro.uvt.sp.project.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
public class WarningCallout extends Component {

    public enum Severity {
        INFO,
        CAUTION,
        WARNING,
        DANGER
    }

    @Enumerated(EnumType.STRING)
    private Severity severity = Severity.WARNING;

    @Column(length = 3000)
    private String message;

    public WarningCallout() {
    }

    public WarningCallout(String message) {
        this(Severity.WARNING, message);
    }

    public WarningCallout(Severity severity, String message) {
        this.severity = severity != null ? severity : Severity.WARNING;
        this.message = message;
    }

    public Severity getSeverity() {
        return severity;
    }

    public void setSeverity(Severity severity) {
        this.severity = severity != null ? severity : Severity.WARNING;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public void print() {
        System.out.println("      [" + severity + "] " + (message != null ? message : ""));
    }
}
