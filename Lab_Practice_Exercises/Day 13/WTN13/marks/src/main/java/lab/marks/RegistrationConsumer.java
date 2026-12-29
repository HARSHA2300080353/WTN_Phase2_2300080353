package lab.marks;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.jdbc.core.JdbcTemplate;

@RestController
public class RegistrationConsumer {
    private final JdbcTemplate db;
    public RegistrationConsumer(JdbcTemplate db) { this.db = db; }

    @KafkaListener(topics="student-events", groupId="day13-marks")
    public void receive(String event) {
        if (!event.startsWith("REGISTERED:")) return;
        String id = UUID.fromString(event.substring("REGISTERED:".length())).toString();
        db.update("INSERT INTO registrations(student_id) VALUES (?) ON DUPLICATE KEY UPDATE student_id=?",id,id);
        System.out.println("Marks received student registration " + id);
    }

    @GetMapping("/api/marks/registrations")
    public List<Map<String,Object>> registrations() {
        return db.queryForList("SELECT student_id AS studentId, received_at AS receivedAt FROM registrations ORDER BY received_at DESC");
    }
}
