package ro.uvt.sp.project.dto;

public record CreateStepRequest(
        int stepNumber,
        String title
) {
}
