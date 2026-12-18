package dev.toolstack.orders;

import jakarta.persistence.EntityManagerFactory;
import java.util.function.Supplier;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Component;

/** Counts the SQL statements Hibernate sends while one "API call" runs. */
@Component
public class SqlCounter {
    private final Statistics stats;

    public SqlCounter(EntityManagerFactory emf) {
        this.stats = emf.unwrap(SessionFactory.class).getStatistics();
    }

    public record Result<T>(T value, long queries) { }

    public <T> Result<T> count(Supplier<T> apiCall) {
        stats.clear();
        T value = apiCall.get();
        return new Result<>(value, stats.getPrepareStatementCount());
    }
}
