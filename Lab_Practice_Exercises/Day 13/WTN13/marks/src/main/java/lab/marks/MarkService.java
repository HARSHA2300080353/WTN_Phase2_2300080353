package lab.marks;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class MarkService {
    private final JdbcTemplate db;
    static final String SELECT = "SELECT id, student_id AS studentId, course_id AS courseId, marks AS marks FROM marks";

    public MarkService(JdbcTemplate db) { this.db = db; }

    public List<Map<String,Object>> list() {
        return db.queryForList(SELECT + " ORDER BY id");
    }

    public Map<String,Object> get(String id) {
        return db.queryForList(SELECT + " WHERE id=?", id).stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Mark not found"));
    }

    @Transactional
    public Map<String,Object> create(MarkInput input) {
        String id = UUID.randomUUID().toString();
        db.update("INSERT INTO marks(id, student_id, course_id, marks) VALUES (?,?,?,?)",
            id, input.studentId(), input.courseId(), input.marks());

        return get(id);
    }

    @Transactional
    public Map<String,Object> update(String id, MarkInput input) {
        db.update("UPDATE marks SET student_id=?, course_id=?, marks=? WHERE id=?", input.studentId(), input.courseId(), input.marks(), id);
        return get(id);
    }

    public void delete(String id) {
        if (db.update("DELETE FROM marks WHERE id=?", id) == 0)
            throw new ResponseStatusException(NOT_FOUND, "Mark not found");
    }
}
