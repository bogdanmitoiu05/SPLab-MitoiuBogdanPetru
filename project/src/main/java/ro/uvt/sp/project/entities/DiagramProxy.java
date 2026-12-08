package ro.uvt.sp.project.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Transient;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@Entity
public class DiagramProxy extends Component {

    private String altText;
    private String filePath;

    @Transient
    private Diagram diagram = null;

    public DiagramProxy() {
    }

    public DiagramProxy(String filePath) {
        this.filePath = filePath;
    }

    public DiagramProxy(String filePath, String altText) {
        this.filePath = filePath;
        this.altText = altText;
    }

    public String getAltText() {
        return altText;
    }

    public void setAltText(String altText) {
        this.altText = altText;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public synchronized Diagram loadDiagram() {
        if (diagram == null) {
            if (filePath == null || filePath.isBlank()) {
                throw new IllegalStateException("Diagram filePath is not set");
            }
            try {
                diagram = new Diagram(getId(), Paths.get(filePath));
            } catch (IOException e) {
                throw new UncheckedIOException("Failed to load diagram from " + filePath, e);
            }
        }
        return diagram;
    }

    @Override
    public void print() {
        if (diagram != null) {
            diagram.print();
        } else if (filePath != null && !filePath.isBlank() && Files.exists(Paths.get(filePath))) {
            loadDiagram().print();
        } else {
            System.out.println("      Diagram: " + (altText != null ? altText : "N/A")
                    + (filePath != null ? " [" + filePath + "]" : ""));
        }
    }
}
