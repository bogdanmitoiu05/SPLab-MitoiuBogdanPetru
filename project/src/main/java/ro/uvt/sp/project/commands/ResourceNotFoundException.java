package ro.uvt.sp.project.commands;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException of(String resourceName, UUID id) {
        return new ResourceNotFoundException(resourceName + " not found with id: " + id);
    }
}
