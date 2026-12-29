package lab.students;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class StudentService {
    private final JdbcTemplate db;
    static final String SELECT = "SELECT id, student_name AS studentName, email AS email, department AS department FROM students";

    public StudentService(JdbcTemplate db) { this.db = db; }

    public List<Map<String,Object>> list() {
        return db.queryForList(SELECT + " ORDER BY id");
    }

    public Map<String,Object> get(String id) {
        return db.queryForList(SELECT + " WHERE id=?", id).stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Student not found"));
    }

    @Transactional
    public Map<String,Object> create(StudentInput input) {
        String id = UUID.randomUUID().toString();
        db.update("INSERT INTO students(id, student_name, email, department) VALUES (?,?,?,?)",
            id, input.studentName(), input.email(), input.department());
        db.update("INSERT INTO pending_events(student_id) VALUES (?)", id);
        return get(id);
    }

    @Transactional
    public Map<String,Object> update(String id, StudentInput input) {
        db.update("UPDATE students SET student_name=?, email=?, department=? WHERE id=?", input.studentName(), input.email(), input.department(), id);
        return get(id);
    }

    public void delete(String id) {
        if (db.update("DELETE FROM students WHERE id=?", id) == 0)
            throw new ResponseStatusException(NOT_FOUND, "Student not found");
    }
}
