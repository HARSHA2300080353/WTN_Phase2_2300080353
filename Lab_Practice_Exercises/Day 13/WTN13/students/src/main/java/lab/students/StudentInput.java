package lab.students;

import jakarta.validation.constraints.*;

public record StudentInput(
    @NotBlank @Size(max=100) String studentName,
    @NotBlank @Email @Size(max=150) String email,
    @NotBlank @Size(max=60) String department
) {}
