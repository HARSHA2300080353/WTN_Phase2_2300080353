package lab.marks;

import jakarta.validation.constraints.*;

public record MarkInput(
    @NotBlank @Size(max=36) String studentId,
    @NotBlank @Size(max=36) String courseId,
    @NotNull @Min(0) @Max(100) Integer marks
) {}
