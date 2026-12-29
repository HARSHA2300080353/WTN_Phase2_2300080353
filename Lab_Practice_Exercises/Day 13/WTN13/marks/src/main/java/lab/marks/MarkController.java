package lab.marks;

import java.util.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DataIntegrityViolationException;
import io.swagger.v3.oas.annotations.Operation;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/marks")
public class MarkController {
    private final MarkService service;
    public MarkController(MarkService service) { this.service = service; }

    @GetMapping
    @Operation(summary="List all marks")
    public List<Map<String,Object>> all() { return service.list(); }

    @GetMapping("/{id}")
    @Operation(summary="Find one mark by ID")
    public Map<String,Object> get(@PathVariable("id") String id) { return service.get(id); }

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary="Create a mark")
    public Map<String,Object> create(@Valid @RequestBody MarkInput input) {
        return service.create(input);
    }

    @PutMapping("/{id}")
    @Operation(summary="Replace the editable fields")
    public Map<String,Object> update(@PathVariable("id") String id, @Valid @RequestBody MarkInput input) {
        return service.update(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    @Operation(summary="Delete a mark by ID")
    public void delete(@PathVariable("id") String id) { service.delete(id); }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(CONFLICT)
    public Map<String,String> conflict() {
        return Map.of("message","Duplicate value, missing reference or record in use");
    }
}
