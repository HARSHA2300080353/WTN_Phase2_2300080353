
package com.wtn.studentopenapi.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Student Management API",
                version = "1.0",
                description = "REST APIs for managing student records using Spring Boot and MySQL"
        )
)
public class OpenAPIConfig {
}
