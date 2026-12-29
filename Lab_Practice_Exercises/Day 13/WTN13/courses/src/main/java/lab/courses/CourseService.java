package lab.courses;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class CourseService {
    private final JdbcTemplate db;
    static final String SELECT = "SELECT id, course_name AS courseName, credits AS credits FROM courses";

    public CourseService(JdbcTemplate db) { this.db = db; }

    public List<Map<String,Object>> list() {
        return db.queryForList(SELECT + " ORDER BY id");
    }

    public Map<String,Object> get(String id) {
        return db.queryForList(SELECT + " WHERE id=?", id).stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Course not found"));
    }

    @Transactional
    public Map<String,Object> create(CourseInput input) {
        String id = UUID.randomUUID().toString();
        db.update("INSERT INTO courses(id, course_name, credits) VALUES (?,?,?)",
            id, input.courseName(), input.credits());

        return get(id);
    }

    @Transactional
    public Map<String,Object> update(String id, CourseInput input) {
        db.update("UPDATE courses SET course_name=?, credits=? WHERE id=?", input.courseName(), input.credits(), id);
        return get(id);
    }

    public void delete(String id) {
        if (db.update("DELETE FROM courses WHERE id=?", id) == 0)
            throw new ResponseStatusException(NOT_FOUND, "Course not found");
    }
}
