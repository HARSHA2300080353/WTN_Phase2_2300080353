package lab.students;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock JdbcTemplate db;
    @InjectMocks StudentService service;

    @Test void retrievesRecord() {
        Map<String,Object> row = Map.of("id","abc");
        when(db.queryForList(StudentService.SELECT + " WHERE id=?", "abc")).thenReturn(List.of(row));
        assertEquals(row, service.get("abc"));
    }

    @Test void missingRecordReturns404() {
        when(db.queryForList(StudentService.SELECT + " WHERE id=?", "missing")).thenReturn(List.of());
        assertEquals(404, assertThrows(ResponseStatusException.class,
            () -> service.get("missing")).getStatusCode().value());
    }

    @Test void deletesRecord() {
        when(db.update("DELETE FROM students WHERE id=?", "abc")).thenReturn(1);
        service.delete("abc");
        verify(db).update("DELETE FROM students WHERE id=?", "abc");
    }
}
