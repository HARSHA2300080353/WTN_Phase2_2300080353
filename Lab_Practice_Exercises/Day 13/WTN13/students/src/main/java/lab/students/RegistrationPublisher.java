package lab.students;

import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import java.util.concurrent.TimeUnit;

@Component
public class RegistrationPublisher {
    private final JdbcTemplate db;
    private final KafkaTemplate<String,String> kafka;
    public RegistrationPublisher(JdbcTemplate db, KafkaTemplate<String,String> kafka) {
        this.db = db;
        this.kafka = kafka;
    }

    // A committed outbox entry survives a broker outage. Delivery can repeat.
    @Scheduled(fixedDelay=1500)
    public void publish() throws Exception {
        for (String id : db.queryForList("SELECT student_id FROM pending_events LIMIT 25", String.class)) {
            kafka.send("student-events", id, "REGISTERED:" + id).get(15, TimeUnit.SECONDS);
            db.update("DELETE FROM pending_events WHERE student_id=?", id);
            System.out.println("Registration published " + id);
        }
    }
}
