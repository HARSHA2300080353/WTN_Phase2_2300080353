package lab.students;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.RestTemplate;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class RegistrationTest {
    @Test void registrationQueuesEventUsingGeneratedId() {
        JdbcTemplate db = mock(JdbcTemplate.class);
        when(db.queryForList(eq(StudentService.SELECT + " WHERE id=?"), anyString()))
            .thenAnswer(call -> List.of(Map.<String,Object>of("id",call.getArgument(1,String.class))));
        var result = new StudentService(db).create(new StudentInput("Ravi","r@example.org","CSE"));
        String id = result.get("id").toString();
        verify(db).update("INSERT INTO students(id, student_name, email, department) VALUES (?,?,?,?)",
            id,"Ravi","r@example.org","CSE");
        verify(db).update("INSERT INTO pending_events(student_id) VALUES (?)",id);
    }

    @Test void repeatedFailureOpensCircuit() {
        RestTemplate client = mock(RestTemplate.class);
        when(client.getForObject("http://courses/api/courses",Object.class))
            .thenThrow(new IllegalStateException("offline"));
        CourseLookup lookup = new CourseLookup(client);
        assertEquals(false,lookup.catalog().get("available"));
        lookup.catalog();
        assertEquals("OPEN",lookup.state());
        lookup.catalog();
        verify(client,times(2)).getForObject("http://courses/api/courses",Object.class);
    }
}
