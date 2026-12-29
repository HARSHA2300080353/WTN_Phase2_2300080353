package lab.courses;

import jakarta.validation.constraints.*;

public record CourseInput(
    @NotBlank @Size(max=100) String courseName,
    @NotNull @Min(1) @Max(8) Integer credits
) {}
