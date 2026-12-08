package ro.uvt.sp.project.entities;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;

public class Diagram {

    private final UUID id;
    private final Path path;
    private final byte[] data;

    public Diagram(UUID id, Path path) throws IOException {
        this.id = id;
        this.path = Objects.requireNonNull(path, "Diagram path must not be null");
        this.data = Files.readAllBytes(path);
    }

    public UUID getId() {
        return id;
    }

    public Path getPath() {
        return path;
    }

    public byte[] getData() {
        return data.clone();
    }

    public void print() {
        System.out.println("      Diagram: " + path + " (" + data.length + " bytes)");
    }
}
